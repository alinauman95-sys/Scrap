package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import kotlin.math.roundToLong
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.Customer
import com.example.data.repository.CustomerAnalyticsManager
import com.example.data.repository.CustomerTargetedOffersManager
import com.example.data.repository.DeviceInstallationItem
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.LeadPriorityTier
import com.example.data.repository.LiveCustomerFilter
import com.example.data.repository.LiveCustomerSortOrder
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.InputSanitizer
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatCustomerPkr(amount: Double): String {
    if (!amount.isFinite()) return "0"
    return String.format(Locale.US, "%,d", amount.roundToLong())
}

@Composable
internal fun AdminLiveCustomersSection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val isUrdu by viewModel.isUrdu.collectAsState()
    val analytics by viewModel.customerAnalytics.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val remoteRelease by viewModel.remoteReleaseConfig.collectAsState()

    val latestVersionName = remoteRelease.latestVersionName.ifBlank { BuildConfig.VERSION_NAME }
    val todayDateStr = remember(analytics.lastRefreshedTime) {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(LiveCustomerFilter.ALL) }
    var sortOrder by remember { mutableStateOf(LiveCustomerSortOrder.MOST_RECENT) }
    var selectedCityFilter by remember { mutableStateOf<String?>(null) }
    var selectedNetworkFilter by remember { mutableStateOf<String?>(null) }
    var showCampaignDialog by remember { mutableStateOf(false) }
    var annotationTargetDevice by remember { mutableStateOf<DeviceInstallationItem?>(null) }
    var directOfferTargetDevice by remember { mutableStateOf<DeviceInstallationItem?>(null) }
    var auditTargetDevice by remember { mutableStateOf<DeviceInstallationItem?>(null) }
    var deleteConfirmDevice by remember { mutableStateOf<DeviceInstallationItem?>(null) }

    // Live 30s ticker so "Online" and "Xm ago" status badges stay accurate even between writes
    LaunchedEffect(latestVersionName) {
        while (true) {
            delay(30_000L)
            viewModel.recomputeLiveCustomerTimes()
        }
    }

    val filteredDevices = remember(
        analytics.recentDevices,
        activeFilter,
        sortOrder,
        searchQuery,
        selectedCityFilter,
        selectedNetworkFilter,
        latestVersionName,
        todayDateStr
    ) {
        val filtered = CustomerAnalyticsManager.filterDevices(
            devices = analytics.recentDevices,
            filter = activeFilter,
            searchQuery = searchQuery,
            cityFilter = selectedCityFilter,
            networkFilter = selectedNetworkFilter,
            latestVersionName = latestVersionName,
            todayDateStr = todayDateStr
        )
        CustomerAnalyticsManager.sortDevices(
            devices = filtered,
            sortOrder = sortOrder,
            latestVersionName = latestVersionName
        )
    }

    val hasAnyFilter = activeFilter != LiveCustomerFilter.ALL ||
        searchQuery.isNotBlank() ||
        selectedCityFilter != null ||
        selectedNetworkFilter != null

    val pulseTransition = rememberInfiniteTransition(label = "live_customer_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("admin_customer_analytics_list"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Live Pulse Hero Banner with Refresh & Share Report
        item {
            val isLive = analytics.onlineUsersNow > 0
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(
                    1.dp,
                    if (isLive) Color(0xFF10B981) else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isLive) {
                                Brush.linearGradient(
                                    listOf(Color(0xFF0F172A), Color(0xFF064E3B))
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surface,
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                    )
                                )
                            }
                        )
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(11.dp)
                                        .graphicsLayer {
                                            if (isLive) {
                                                scaleX = pulseScale
                                                scaleY = pulseScale
                                            }
                                        }
                                        .clip(CircleShape)
                                        .background(if (isLive) Color(0xFF10B981) else Color(0xFF94A3B8))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isUrdu) "لائیو کسٹمرز ٹریکر (LIVE)" else "LIVE CUSTOMER TELEMETRY",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLive) Color(0xFF34D399) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    letterSpacing = 0.6.sp
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.sendLiveAudienceReport(context) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("analytics_share_report_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share Live Customer Report",
                                        tint = if (isLive) Color(0xFF34D399) else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.refreshAnalytics(context) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("analytics_refresh_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh Customer Analytics",
                                        tint = if (isLive) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (isUrdu) {
                                "${analytics.onlineUsersNow} کسٹمرز ابھی لائیو ہیں"
                            } else {
                                "${analytics.onlineUsersNow} Customers Online Now"
                            },
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isLive) Color.White else MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (isUrdu) {
                                "آخری 1 گھنٹہ: ${analytics.activeLastHour} • کل ${analytics.totalInstalledUsers} ڈیوائسز (${analytics.signedInUsersCount} سائن اِن / ${analytics.guestUsersCount} گیسٹ) • سنک: ${analytics.lastRefreshedTime}"
                            } else {
                                "Last 1h: ${analytics.activeLastHour} • Total ${analytics.totalInstalledUsers} installs (${analytics.signedInUsersCount} signed-in / ${analytics.guestUsersCount} guest) • Synced: ${analytics.lastRefreshedTime}"
                            },
                            fontSize = 11.sp,
                            color = if (isLive) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )

                        if (analytics.isError && !analytics.errorMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFDC2626).copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFFCA5A5),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = analytics.errorMessage ?: "Analytics sync error",
                                        fontSize = 10.5.sp,
                                        color = if (isLive) Color.White else Color(0xFFDC2626),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Metrics Grid (2x2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsKpiCard(
                        icon = Icons.Default.Smartphone,
                        label = if (isUrdu) "کل انسٹالز" else "Total Installs",
                        value = "${analytics.totalInstalledUsers}",
                        subtitle = if (isUrdu) {
                            "${analytics.urduUsersCount} اردو • ${analytics.englishUsersCount} English"
                        } else {
                            "${analytics.signedInUsersCount} Signed-In • ${analytics.guestUsersCount} Guest"
                        },
                        accentColor = MaterialTheme.colorScheme.primary,
                        isSelected = activeFilter == LiveCustomerFilter.ALL,
                        onClick = { activeFilter = LiveCustomerFilter.ALL },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analytics_total_installs")
                    )

                    AnalyticsKpiCard(
                        icon = Icons.Default.People,
                        label = if (isUrdu) "آج کے کسٹمرز" else "Active Today",
                        value = "${analytics.activeToday}",
                        subtitle = if (isUrdu) "آخری 1 گھنٹہ: ${analytics.activeLastHour}" else "Last 1h: ${analytics.activeLastHour} active",
                        accentColor = Color(0xFF059669),
                        isSelected = activeFilter == LiveCustomerFilter.ACTIVE_TODAY,
                        onClick = { activeFilter = LiveCustomerFilter.ACTIVE_TODAY },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analytics_active_today")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnalyticsKpiCard(
                        icon = Icons.Default.FlashOn,
                        label = if (isUrdu) "ابھی لائیو (5m)" else "Online Now (5m)",
                        value = "${analytics.onlineUsersNow}",
                        subtitle = if (isUrdu) "ریئل ٹائم موجود" else "Live heartbeat active",
                        accentColor = Color(0xFFD97706),
                        isSelected = activeFilter == LiveCustomerFilter.ONLINE_NOW,
                        onClick = { activeFilter = LiveCustomerFilter.ONLINE_NOW },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analytics_online_now")
                    )

                    AnalyticsKpiCard(
                        icon = Icons.Default.Phone,
                        label = if (isUrdu) "محفوظ نمبرز" else "Saved Numbers",
                        value = "${analytics.registeredDealersCount}",
                        subtitle = if (isUrdu) "بغیر نمبر: ${analytics.unregisteredCount}" else "No Phone: ${analytics.unregisteredCount}",
                        accentColor = Color(0xFF2563EB),
                        isSelected = activeFilter == LiveCustomerFilter.REGISTERED,
                        onClick = { activeFilter = LiveCustomerFilter.REGISTERED },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analytics_registered_numbers")
                    )
                }
            }
        }

        // 2b. CRM Pipeline, Retention & Follow-Up Telemetry Strip
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_pipeline_strip")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) "لاٹ پائپ لائن اور فالو اپ" else "CRM Pipeline & Retention",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldPrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Rs. ${formatCustomerPkr(analytics.totalPipelinePkr)}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PipelineMiniTile(
                            label = if (isUrdu) "فالو اپ باقی" else "Follow-Up",
                            value = "${analytics.uncontactedHotLeadsCount}",
                            accent = if (analytics.uncontactedHotLeadsCount > 0) Color(0xFFEA580C) else EmeraldPrimary,
                            isSelected = activeFilter == LiveCustomerFilter.UNCONTACTED_HOT,
                            onClick = {
                                activeFilter = if (activeFilter == LiveCustomerFilter.UNCONTACTED_HOT) {
                                    LiveCustomerFilter.ALL
                                } else {
                                    LiveCustomerFilter.UNCONTACTED_HOT
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("analytics_followup_tile")
                        )
                        PipelineMiniTile(
                            label = if (isUrdu) "پرانے گاہک" else "Repeat 2+",
                            value = "${analytics.repeatUsersCount}",
                            accent = Color(0xFF2563EB),
                            isSelected = activeFilter == LiveCustomerFilter.REPEAT_BUYERS,
                            onClick = {
                                activeFilter = if (activeFilter == LiveCustomerFilter.REPEAT_BUYERS) {
                                    LiveCustomerFilter.ALL
                                } else {
                                    LiveCustomerFilter.REPEAT_BUYERS
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("analytics_repeat_tile")
                        )
                        PipelineMiniTile(
                            label = if (isUrdu) "آج نئے" else "New Today",
                            value = "${analytics.newTodayCount}",
                            accent = Color(0xFF7C3AED),
                            isSelected = activeFilter == LiveCustomerFilter.NEW_TODAY,
                            onClick = {
                                activeFilter = if (activeFilter == LiveCustomerFilter.NEW_TODAY) {
                                    LiveCustomerFilter.ALL
                                } else {
                                    LiveCustomerFilter.NEW_TODAY
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("analytics_new_today_tile")
                        )
                        PipelineMiniTile(
                            label = if (isUrdu) "لائیو آفرز" else "Offers Sent",
                            value = "${analytics.directOffersActiveCount}",
                            accent = EmeraldPrimary,
                            isSelected = false,
                            onClick = { showCampaignDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (analytics.clockSkewDevicesCount > 0) {
                        Text(
                            text = if (isUrdu) {
                                "نوٹ: ${analytics.clockSkewDevicesCount} ڈیوائسز کی گھڑی غلط تھی — سرور ٹائم سے درست کیا گیا۔"
                            } else {
                                "Audit Note: ${analytics.clockSkewDevicesCount} device clock(s) corrected via authoritative server timestamp."
                            },
                            fontSize = 10.sp,
                            color = Color(0xFFD97706)
                        )
                    }
                }
            }
        }

        // 3. Notification Reach & App Version Health Card
        item {
            val total = analytics.totalInstalledUsers
            val reachRatio = if (total > 0) {
                (analytics.notificationsEnabledCount.toFloat() / total.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val reachPercent = (reachRatio * 100).toInt()
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_notification_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "نوٹیفکیشن و ورژن صورتحال" else "Alerts Reach & Version Health",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldPrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "$reachPercent% Reach",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldPrimary.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("analytics_notif_active")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isUrdu) "الرٹس آن" else "Alerts ON",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${analytics.notificationsEnabledCount}/$total",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = if (isUrdu) "بند: ${analytics.notificationsBlockedCount}" else "Off: ${analytics.notificationsBlockedCount}",
                                    fontSize = 9.5.sp,
                                    color = if (analytics.notificationsBlockedCount > 0) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("analytics_notif_blocked")
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF2563EB).copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("analytics_notif_delivered")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isUrdu) "پہنچ چکے" else "Delivered",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${analytics.notificationsDeliveredCount}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2563EB)
                                )
                                Text(
                                    text = if (isUrdu) "تصدیق شدہ" else "Confirmed",
                                    fontSize = 9.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val outdatedTone = if (analytics.outdatedVersionCount > 0) Color(0xFFD97706) else Color(0xFF059669)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = outdatedTone.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, outdatedTone.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    activeFilter = if (analytics.outdatedVersionCount > 0) {
                                        LiveCustomerFilter.OUTDATED_APP
                                    } else {
                                        LiveCustomerFilter.ALL
                                    }
                                }
                                .testTag("analytics_outdated_card")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isUrdu) "پرانا ورژن" else "Outdated",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${analytics.outdatedVersionCount}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = outdatedTone
                                )
                                Text(
                                    text = "< v$latestVersionName",
                                    fontSize = 9.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { reachRatio },
                        color = EmeraldPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )

                    if (analytics.versionBreakdown.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            analytics.versionBreakdown.forEach { (ver, count) ->
                                val isOld = CustomerAnalyticsManager.isVersionOutdated(ver, latestVersionName)
                                val chipColor = if (isOld) Color(0xFFD97706) else EmeraldPrimary
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = chipColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, chipColor.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "v$ver: $count",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = chipColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Live Market Demand, Active Screens & Segmented Offer Campaign
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("analytics_demand_insights_card")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Whatshot,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "لائیو ڈیمانڈ اور کسٹمر آفرز" else "Live Demand & Offer Campaigns",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { showCampaignDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("live_send_campaign_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isUrdu) "آفر بھیجیں" else "Send Offer",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val hiSelected = activeFilter == LiveCustomerFilter.HIGH_INTENT
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (hiSelected) Color(0xFFD97706) else Color(0xFFD97706).copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    activeFilter = if (hiSelected) LiveCustomerFilter.ALL else LiveCustomerFilter.HIGH_INTENT
                                }
                                .testTag("analytics_high_intent_kpi")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = if (isUrdu) "سودے / کوٹ والے" else "High Intent Buyers",
                                    fontSize = 10.sp,
                                    color = if (hiSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${analytics.highIntentCount}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (hiSelected) Color.White else Color(0xFFD97706)
                                )
                            }
                        }

                        val vipSelected = activeFilter == LiveCustomerFilter.VIP_TAGGED
                        val vipAccent = Color(0xFF7C3AED)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (vipSelected) vipAccent else vipAccent.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, vipAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    activeFilter = if (vipSelected) LiveCustomerFilter.ALL else LiveCustomerFilter.VIP_TAGGED
                                }
                                .testTag("analytics_vip_tagged_kpi")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text(
                                    text = if (isUrdu) "ٹیگ / VIP کسٹمرز" else "VIP / Tagged Notes",
                                    fontSize = 10.sp,
                                    color = if (vipSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${analytics.vipTaggedCount}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (vipSelected) Color.White else vipAccent
                                )
                            }
                        }
                    }

                    if (analytics.activeScreensBreakdown.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isUrdu) "ابھی کس اسکرین پر ہیں:" else "Active Screens Right Now:",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                analytics.activeScreensBreakdown.forEach { (screen, count) ->
                                    val screenAccent = Color(0xFF4F46E5)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = screenAccent.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, screenAccent.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                searchQuery = if (searchQuery.equals(screen, ignoreCase = true)) "" else screen
                                            }
                                    ) {
                                        Text(
                                            text = "$screen: $count",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = screenAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (analytics.topSearchedIcs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isUrdu) "سب سے زیادہ سرچ ہونے والی آئی سی:" else "Top Searched IC Chips:",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                analytics.topSearchedIcs.forEach { (ic, count) ->
                                    val icAccent = Color(0xFF0891B2)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = icAccent.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, icAccent.copy(alpha = 0.35f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                searchQuery = if (searchQuery.equals(ic, ignoreCase = true)) "" else ic
                                            }
                                    ) {
                                        Text(
                                            text = "IC: $ic ($count)",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = icAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (analytics.topViewedCategories.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (isUrdu) "زیادہ دیکھی جانے والی کیٹیگریز:" else "Top Viewed Categories:",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                analytics.topViewedCategories.forEach { (cat, count) ->
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                searchQuery = if (searchQuery.equals(cat, ignoreCase = true)) "" else cat
                                            }
                                    ) {
                                        Text(
                                            text = "$cat ($count)",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Interactive Network & City Filter Strips
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SignalCellularAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "نیٹ ورک و شہر فلٹر (Tap to Filter)" else "SIM Network & City Filter (Tap to Filter)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (selectedCityFilter != null || selectedNetworkFilter != null) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedCityFilter = null
                                        selectedNetworkFilter = null
                                    }
                            ) {
                                Text(
                                    text = if (isUrdu) "فلٹر صاف کریں" else "Clear",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (analytics.networkBreakdown.isEmpty()) {
                        Text(
                            text = if (isUrdu) "کوئی نیٹ ورک ڈیٹا ابھی موجود نہیں" else "No network data recorded yet.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            analytics.networkBreakdown.forEach { (networkName, count) ->
                                val isSelected = selectedNetworkFilter.equals(networkName, ignoreCase = true)
                                val badgeColor = when {
                                    networkName.contains("Jazz", ignoreCase = true) -> Color(0xFFDC2626)
                                    networkName.contains("Zong", ignoreCase = true) -> Color(0xFF16A34A)
                                    networkName.contains("Telenor", ignoreCase = true) -> Color(0xFF0284C7)
                                    networkName.contains("Ufone", ignoreCase = true) -> Color(0xFFEA580C)
                                    networkName.contains("Wi-Fi", ignoreCase = true) -> Color(0xFF7C3AED)
                                    else -> Color(0xFF059669)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) badgeColor else badgeColor.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, if (isSelected) badgeColor else badgeColor.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            selectedNetworkFilter = if (isSelected) null else networkName
                                        }
                                        .testTag("network_filter_${networkName.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = networkName,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else badgeColor
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isSelected) Color.White.copy(alpha = 0.25f) else badgeColor)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "$count",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (analytics.cityBreakdown.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            analytics.cityBreakdown.forEach { (city, count) ->
                                val isSelected = selectedCityFilter.equals(city, ignoreCase = true)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            selectedCityFilter = if (isSelected) null else city
                                        }
                                        .testTag("city_filter_${city.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = city,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.24f)
                                                    else MaterialTheme.colorScheme.primary
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "$count",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = if (isUrdu) {
                            "📍 فاصلہ ${analytics.referenceCity} منڈی سے کسٹمر کے شہر کے مطابق تخمینہ لگایا جاتا ہے۔"
                        } else {
                            "📍 Distances are estimated from ${analytics.referenceCity} based on each customer's registered Mandi City."
                        },
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 5. Search Bar + Smart Segment Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isUrdu) "نام، فون، شہر، IC کوڈ، ٹیگ یا نوٹ تلاش کریں..." else "Search name, phone, city, IC code, tag, note...",
                            fontSize = 12.sp
                        )
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear Search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_customer_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LiveCustomerFilter.values().forEach { filterOption ->
                        val chipCount = when (filterOption) {
                            LiveCustomerFilter.ALL -> analytics.totalInstalledUsers
                            LiveCustomerFilter.ONLINE_NOW -> analytics.onlineUsersNow
                            LiveCustomerFilter.ACTIVE_TODAY -> analytics.activeToday
                            LiveCustomerFilter.NEARBY_150KM -> analytics.nearby150KmCount
                            LiveCustomerFilter.HIGH_INTENT -> analytics.highIntentCount
                            LiveCustomerFilter.UNCONTACTED_HOT -> analytics.uncontactedHotLeadsCount
                            LiveCustomerFilter.VIP_TAGGED -> analytics.vipTaggedCount
                            LiveCustomerFilter.REGISTERED -> analytics.registeredDealersCount
                            LiveCustomerFilter.REPEAT_BUYERS -> analytics.repeatUsersCount
                            LiveCustomerFilter.NEW_TODAY -> analytics.newTodayCount
                            LiveCustomerFilter.SIGNED_IN -> analytics.signedInUsersCount
                            LiveCustomerFilter.ALERTS_BLOCKED -> analytics.notificationsBlockedCount
                            LiveCustomerFilter.OUTDATED_APP -> analytics.outdatedVersionCount
                            LiveCustomerFilter.UNREGISTERED -> analytics.unregisteredCount
                        }
                        val isSelected = activeFilter == filterOption
                        FilterChip(
                            selected = isSelected,
                            onClick = { activeFilter = filterOption },
                            label = {
                                Text(
                                    text = "${if (isUrdu) filterOption.labelUr else filterOption.labelEn} ($chipCount)",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("live_filter_${filterOption.name.lowercase()}")
                        )
                    }
                }

                // Sort Order Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    LiveCustomerSortOrder.values().forEach { orderOption ->
                        val selectedSort = sortOrder == orderOption
                        FilterChip(
                            selected = selectedSort,
                            onClick = { sortOrder = orderOption },
                            label = {
                                Text(
                                    text = if (isUrdu) orderOption.labelUr else orderOption.labelEn,
                                    fontSize = 10.5.sp,
                                    fontWeight = if (selectedSort) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("live_sort_${orderOption.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // 6. Filtered Devices Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUrdu) {
                        "لائیو کسٹمر ڈیوائسز (${filteredDevices.size})"
                    } else {
                        "Live Customer Devices (${filteredDevices.size})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (hasAnyFilter) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val label = buildString {
                                    append(if (isUrdu) activeFilter.labelUr else activeFilter.labelEn)
                                    selectedCityFilter?.let { append(" • $it") }
                                    selectedNetworkFilter?.let { append(" • $it") }
                                    if (searchQuery.isNotBlank()) append(" • \"${searchQuery.trim()}\"")
                                }
                                viewModel.sendLiveAudienceReport(
                                    context = context,
                                    filteredDevices = filteredDevices,
                                    activeFilterLabel = label
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("live_share_filtered_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = if (isUrdu) "فلٹر رپورٹ شیئر کریں" else "Share Filtered Segment Report",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        TextButton(
                            onClick = {
                                activeFilter = LiveCustomerFilter.ALL
                                searchQuery = ""
                                selectedCityFilter = null
                                selectedNetworkFilter = null
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "سب دکھائیں" else "Reset All",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }
                }
            }
        }

        if (filteredDevices.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = if (hasAnyFilter) {
                                if (isUrdu) "اس فلٹر میں کوئی کسٹمر نہیں ملا" else "No customers match the active filters."
                            } else {
                                if (isUrdu) "کسٹمرز کے ایپ کھولنے پر ڈیٹا یہاں لائیو نظر آئے گا..." else "Customer device telemetry will appear here as users open the app."
                            },
                            fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (hasAnyFilter) {
                            OutlinedButton(
                                onClick = {
                                    activeFilter = LiveCustomerFilter.ALL
                                    searchQuery = ""
                                    selectedCityFilter = null
                                    selectedNetworkFilter = null
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (isUrdu) "فلٹر ختم کریں" else "Clear Filters")
                            }
                        }
                    }
                }
            }
        } else {
            items(filteredDevices, key = { it.deviceId }) { device ->
                val khataMatch = remember(device, customers) {
                    viewModel.findKhataCustomerForDevice(device)
                }
                val isOutdated = remember(device.appVersion, latestVersionName) {
                    CustomerAnalyticsManager.isVersionOutdated(device.appVersion, latestVersionName)
                }
                LiveCustomerDeviceCard(
                    device = device,
                    khataMatch = khataMatch,
                    isOutdated = isOutdated,
                    referenceCity = analytics.referenceCity,
                    isUrdu = isUrdu,
                    onCall = {
                        val safePhone = InputSanitizer.sanitizeDialPhone(device.customerPhone)
                        if (safePhone.isBlank()) {
                            Toast.makeText(context, "Invalid customer phone number", Toast.LENGTH_SHORT).show()
                        } else {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", safePhone, null))
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Phone: $safePhone", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onWhatsApp = { viewModel.sendLiveCustomerWhatsApp(context, device, includeUpdateLink = false) },
                    onSendUpdate = { viewModel.sendLiveCustomerWhatsApp(context, device, includeUpdateLink = true) },
                    onAddToKhata = { viewModel.saveLiveDeviceToKhata(context, device) },
                    onOpenPosBill = { viewModel.openLiveDeviceInPosBilling(context, device) },
                    onCopyId = {
                        runCatching {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText("Device ID", device.deviceId))
                            Toast.makeText(
                                context,
                                if (isUrdu) "ڈیوائس آئی ڈی کاپی ہو گئی" else "Copied device ID: ${device.deviceId}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onEditTagAndNote = { annotationTargetDevice = device },
                    onSendDirectOffer = { directOfferTargetDevice = device },
                    onClearDirectOffer = {
                        viewModel.clearDirectOfferForLiveCustomer(context, device.deviceId) { ok ->
                            Toast.makeText(
                                context,
                                if (ok) {
                                    if (isUrdu) "آفر ختم کر دی گئی" else "Direct offer cleared"
                                } else {
                                    if (isUrdu) "آفر ختم نہیں ہو سکی" else "Failed to clear offer"
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onInspectDevice = { auditTargetDevice = device }
                )
            }
        }

        // Privacy note at bottom
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isUrdu) {
                            "اینڈرائیڈ پرائیویسی پالیسی کے تحت کسٹمر جب سیٹنگز میں اپنا نام اور موبائل نمبر محفوظ کرتا ہے تو وہ یہاں 1-Tap کال، واٹس ایپ اور POS بلنگ بٹن کے ساتھ خودکار آ جاتا ہے۔ اسکرین سرگرمی، IC دلچسپی اور ٹارگٹڈ آفرز لائیو سنک ہوتی ہیں۔"
                        } else {
                            "Per Android privacy safeguards, customer contact numbers appear once voluntarily saved in Settings. Live screen view, last IC interest, lot intent, VIP notes, and targeted offers sync in real time."
                        },
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
                        lineHeight = 14.5.sp
                    )
                }
            }
        }
    }

    if (showCampaignDialog) {
        LiveSegmentedCampaignDialog(
            availableCities = analytics.cityBreakdown.keys.toList(),
            defaultCity = selectedCityFilter ?: "Pakpattan",
            latestVersionName = latestVersionName,
            isUrdu = isUrdu,
            onDismiss = { showCampaignDialog = false },
            onSend = { targetType, targetValue, title, message ->
                viewModel.sendSegmentedOfferBroadcast(
                    context = context,
                    targetType = targetType,
                    targetValue = targetValue,
                    title = title,
                    message = message,
                    active = true
                ) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) {
                            if (isUrdu) "لائیو آفر تمام منتخب کسٹمرز کو بھیج دی گئی!" else "Live campaign offer sent!"
                        } else {
                            if (isUrdu) "آفر بھیجنے میں مسئلہ آیا" else "Failed to send campaign offer"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                    if (ok) showCampaignDialog = false
                }
            },
            onDeactivate = {
                viewModel.sendSegmentedOfferBroadcast(
                    context = context,
                    targetType = "ALL",
                    targetValue = "",
                    title = "Ended",
                    message = "-",
                    active = false
                ) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) {
                            if (isUrdu) "پچھلی آفر مہم بند کر دی گئی" else "Active campaign turned off"
                        } else {
                            if (isUrdu) "آفر بند نہیں ہو سکی" else "Failed to turn off campaign"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                    if (ok) showCampaignDialog = false
                }
            }
        )
    }

    annotationTargetDevice?.let { targetDevice ->
        AdminTagNoteDialog(
            device = targetDevice,
            isUrdu = isUrdu,
            onDismiss = { annotationTargetDevice = null },
            onSave = { tag, note ->
                viewModel.updateAdminCustomerAnnotation(
                    context = context,
                    deviceId = targetDevice.deviceId,
                    adminTag = tag,
                    adminNote = note
                ) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) {
                            if (isUrdu) "ٹیگ اور پرائیویٹ نوٹ محفوظ ہو گیا" else "VIP tag & note saved!"
                        } else {
                            if (isUrdu) "محفوظ کرنے میں ناکامی" else "Failed to save tag & note"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                    if (ok) annotationTargetDevice = null
                }
            }
        )
    }

    directOfferTargetDevice?.let { targetDevice ->
        DirectDeviceOfferDialog(
            device = targetDevice,
            isUrdu = isUrdu,
            onDismiss = { directOfferTargetDevice = null },
            onSend = { title, message ->
                viewModel.sendDirectOfferToLiveCustomer(
                    context = context,
                    device = targetDevice,
                    title = title,
                    message = message
                ) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) {
                            if (isUrdu) "اس کسٹمر کو خصوصی آفر بھیج دی گئی!" else "Direct offer sent to device!"
                        } else {
                            if (isUrdu) "آفر بھیجنے میں ناکامی" else "Failed to send direct offer"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                    if (ok) directOfferTargetDevice = null
                }
            }
        )
    }

    auditTargetDevice?.let { targetDevice ->
        val khataMatch = remember(targetDevice, customers) {
            viewModel.findKhataCustomerForDevice(targetDevice)
        }
        val isOutdated = remember(targetDevice.appVersion, latestVersionName) {
            CustomerAnalyticsManager.isVersionOutdated(targetDevice.appVersion, latestVersionName)
        }
        LiveDeviceAuditDialog(
            device = targetDevice,
            khataMatch = khataMatch,
            isOutdated = isOutdated,
            referenceCity = analytics.referenceCity,
            isUrdu = isUrdu,
            onDismiss = { auditTargetDevice = null },
            onCopyId = {
                runCatching {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    clipboard?.setPrimaryClip(ClipData.newPlainText("Device ID", targetDevice.deviceId))
                    Toast.makeText(context, "Copied: ${targetDevice.deviceId}", Toast.LENGTH_SHORT).show()
                }
            },
            onCopyPhone = {
                if (targetDevice.customerPhone.isNotBlank()) {
                    runCatching {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("Phone", targetDevice.customerPhone))
                        Toast.makeText(context, "Copied: ${targetDevice.customerPhone}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onWhatsApp = {
                viewModel.sendLiveCustomerWhatsApp(context, targetDevice, includeUpdateLink = false)
            },
            onEditTagAndNote = {
                auditTargetDevice = null
                annotationTargetDevice = targetDevice
            },
            onSendDirectOffer = {
                auditTargetDevice = null
                directOfferTargetDevice = targetDevice
            },
            onRequestDelete = {
                auditTargetDevice = null
                deleteConfirmDevice = targetDevice
            }
        )
    }

    deleteConfirmDevice?.let { targetDevice ->
        var isDeleting by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { if (!isDeleting) deleteConfirmDevice = null },
            title = {
                Text(
                    text = if (isUrdu) "ڈیوائس ریکارڈ حذف کریں؟" else "Delete Device Record?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isUrdu) {
                        "کیا آپ واقعی '${targetDevice.customerName.ifBlank { targetDevice.deviceModel }}' (${targetDevice.deviceId.take(12)}) کا ریکارڈ حذف کرنا چاہتے ہیں؟ یہ ٹیسٹ یا پرانی ڈیوائس ہٹانے کے لیے ہے۔"
                    } else {
                        "Remove installation telemetry for '${targetDevice.customerName.ifBlank { targetDevice.deviceModel }}' (${targetDevice.deviceId.take(12)})? It will re-register automatically if the device opens the app again."
                    },
                    fontSize = 12.5.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDeleting = true
                        viewModel.deleteLiveCustomerDevice(context, targetDevice.deviceId) { ok ->
                            isDeleting = false
                            deleteConfirmDevice = null
                            Toast.makeText(
                                context,
                                if (ok) {
                                    if (isUrdu) "ڈیوائس ریکارڈ حذف ہو گیا" else "Device record deleted"
                                } else {
                                    if (isUrdu) "حذف کرنے میں ناکامی" else "Failed to delete device"
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    enabled = !isDeleting,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_device_btn")
                ) {
                    Text(if (isUrdu) "حذف کریں" else "Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteConfirmDevice = null },
                    enabled = !isDeleting,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isUrdu) "منسوخ" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun PipelineMiniTile(
    label: String,
    value: String,
    accent: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) accent else accent.copy(alpha = 0.09f),
        border = BorderStroke(1.dp, if (isSelected) accent else accent.copy(alpha = 0.35f)),
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                fontSize = 9.5.sp,
                color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = if (isSelected) Color.White else accent
            )
        }
    }
}

@Composable
private fun AnalyticsKpiCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) accentColor.copy(alpha = 0.11f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(13.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = accentColor
            )
            Text(
                text = subtitle,
                fontSize = 9.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LiveCustomerDeviceCard(
    device: DeviceInstallationItem,
    khataMatch: Customer?,
    isOutdated: Boolean,
    referenceCity: String,
    isUrdu: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onSendUpdate: () -> Unit,
    onAddToKhata: () -> Unit,
    onOpenPosBill: () -> Unit,
    onCopyId: () -> Unit,
    onEditTagAndNote: () -> Unit,
    onSendDirectOffer: () -> Unit,
    onClearDirectOffer: () -> Unit,
    onInspectDevice: () -> Unit
) {
    val displayTitle = device.customerName.ifBlank { device.deviceModel }
    val seenClockText = remember(device.lastActiveAt) {
        if (device.lastActiveAt > 0L) {
            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(device.lastActiveAt))
        } else {
            ""
        }
    }
    val firstSeenFormatted = remember(device.firstSeenAt) {
        if (device.firstSeenAt > 0L) {
            SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(device.firstSeenAt))
        } else {
            ""
        }
    }
    val statusBadgeText = when {
        device.isOnline -> if (isUrdu) "آن لائن" else "Online"
        device.lastActiveAgoMinutes <= 0L -> if (isUrdu) "ابھی" else "Just now"
        device.lastActiveAgoMinutes < 60L -> "${device.lastActiveAgoMinutes}m • $seenClockText"
        device.lastActiveAgoMinutes < 1440L -> "${device.lastActiveAgoMinutes / 60}h • $seenClockText"
        else -> "${device.lastActiveAgoMinutes / 1440}d ago"
    }
    val tagAccentColor = when {
        device.adminTag.equals("Blocked", ignoreCase = true) -> Color(0xFFDC2626)
        device.adminTag.contains("VIP", ignoreCase = true) -> Color(0xFFD97706)
        device.adminTag.contains("Hot", ignoreCase = true) -> Color(0xFFEA580C)
        else -> Color(0xFF7C3AED)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (device.isOnline) {
                EmeraldPrimary.copy(alpha = 0.08f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            1.dp,
            if (device.isOnline) EmeraldPrimary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("live_device_card_${device.deviceId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Avatar + Title + VIP Tag + City + Online/Seen Status Pill
            val avatarInitials = remember(displayTitle) {
                displayTitle.trim().split(" ").filter { it.isNotBlank() }.take(2)
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "C" }
            }
            val avatarBg = when {
                device.isOnline -> EmeraldPrimary
                device.leadTier == LeadPriorityTier.HOT_LEAD -> Color(0xFFDC2626)
                device.adminTag.contains("VIP", ignoreCase = true) -> Color(0xFFD97706)
                !device.isGuestDevice -> Color(0xFF2563EB)
                else -> Color(0xFF475569)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(modifier = Modifier.padding(end = 10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(avatarBg.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avatarInitials,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = avatarBg
                        )
                    }
                    if (device.isOnline) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(2.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (!device.isGuestDevice) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "Signed-In Account",
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        if (device.adminTag.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = tagAccentColor.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, tagAccentColor.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = device.adminTag,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tagAccentColor,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        val tierColor = when (device.leadTier) {
                            LeadPriorityTier.HOT_LEAD -> Color(0xFFDC2626)
                            LeadPriorityTier.WARM_LEAD -> Color(0xFFD97706)
                            LeadPriorityTier.RETURNING -> Color(0xFF2563EB)
                            LeadPriorityTier.NEW_INSTALL -> Color(0xFF059669)
                        }
                        if (device.leadScore > 0 || device.leadTier != LeadPriorityTier.NEW_INSTALL) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = tierColor.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, tierColor.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "${if (isUrdu) device.leadTier.labelUr else device.leadTier.labelEn} • ${device.leadScore}",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tierColor,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = buildString {
                            if (device.customerName.isNotBlank()) {
                                append(device.deviceModel).append(" • ")
                            }
                            append(device.city)
                            append(" • ")
                            append(if (device.language == "ur") "اردو" else "EN")
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (device.isOnline) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = statusBadgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (device.isOnline) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    val verColor = if (isOutdated) Color(0xFFD97706) else Color(0xFF059669)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = verColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, verColor.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = if (isOutdated) "Old v${device.appVersion}" else "v${device.appVersion}",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = verColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Telemetry Metadata Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val distKm = device.distanceKm
                val distAccent = when {
                    distKm == null -> MaterialTheme.colorScheme.onSurfaceVariant
                    distKm <= 0 -> Color(0xFF059669)
                    distKm <= 150 -> Color(0xFF0284C7)
                    else -> Color(0xFFD97706)
                }
                val distBadgeText = CustomerAnalyticsManager.formatDistanceLabel(
                    distanceKm = distKm,
                    customerCity = device.city,
                    baseCity = referenceCity,
                    isUrdu = isUrdu
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = distAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, distAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("live_device_distance_${device.deviceId}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = distAccent,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = distBadgeText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = distAccent
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (device.networkInfo.contains("Wi-Fi", ignoreCase = true)) {
                                Icons.Default.Wifi
                            } else {
                                Icons.Default.SignalCellularAlt
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = device.networkInfo,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val notifColor = when {
                    device.notificationsEnabled -> EmeraldPrimary
                    !device.notificationPermissionGranted -> Color(0xFFDC2626)
                    else -> Color(0xFFD97706)
                }
                val notifText = when {
                    device.notificationsEnabled -> if (isUrdu) "الرٹس آن" else "Alerts ON"
                    !device.notificationPermissionGranted -> if (isUrdu) "OS بلاک" else "OS Blocked"
                    else -> if (isUrdu) "سوئچ آف" else "Alerts Off"
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = notifColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, notifColor.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (device.notificationsEnabled) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Default.NotificationsOff
                            },
                            contentDescription = null,
                            tint = notifColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = notifText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = notifColor
                        )
                    }
                }

                if (device.currentScreen.isNotBlank()) {
                    val screenAccent = Color(0xFF4F46E5)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = screenAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, screenAccent.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = screenAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = device.currentScreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = screenAccent
                            )
                        }
                    }
                }

                if (device.lastSearchedIc.isNotBlank()) {
                    val icAccent = Color(0xFF0891B2)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = icAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, icAccent.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = icAccent,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "IC: ${device.lastSearchedIc}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = icAccent
                            )
                        }
                    }
                }

                if (device.lastViewedCategory.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = device.lastViewedCategory,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                if (device.quotesCount > 0 || device.lastQuoteTotalPkr > 0.0) {
                    val quoteAccent = Color(0xFFD97706)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = quoteAccent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, quoteAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = if (device.lastQuoteTotalPkr > 0.0) {
                                "${device.quotesCount} Quotes • Rs. ${formatCustomerPkr(device.lastQuoteTotalPkr)}"
                            } else {
                                "${device.quotesCount} Quotes"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = quoteAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                ) {
                    val visitText = buildString {
                        append("${device.sessionCount} ")
                        append(if (isUrdu) "وزٹس" else "visits")
                        if (firstSeenFormatted.isNotBlank()) {
                            append(" • ")
                            append(if (isUrdu) "$firstSeenFormatted سے" else "Since $firstSeenFormatted")
                        }
                    }
                    Text(
                        text = visitText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                if (device.lastNotificationAt > 0L) {
                    val lastAlertFormatted = remember(device.lastNotificationAt) {
                        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                            .format(Date(device.lastNotificationAt))
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF2563EB).copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = if (isUrdu) "آخری الرٹ: $lastAlertFormatted" else "Last Alert: $lastAlertFormatted",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF2563EB),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onCopyId)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Device ID",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = device.deviceId.take(10),
                            fontSize = 9.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Admin Private Note Strip if saved
            if (device.adminNote.isNotBlank()) {
                val noteAccent = Color(0xFF7C3AED)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = noteAccent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, noteAccent.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onEditTagAndNote)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = noteAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isUrdu) "نوٹ: ${device.adminNote}" else "Admin Note: ${device.adminNote}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Active Targeted Offer Strip if active
            if (device.directOfferActive && device.directOfferText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isUrdu) "بھیجی گئی آفر: ${device.directOfferText}" else "Active Offer: ${device.directOfferText}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onClearDirectOffer,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("live_device_clear_offer_${device.deviceId}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isUrdu) "آفر ختم کریں" else "Clear Direct Offer",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Khata Match Strip if linked
            if (khataMatch != null) {
                val hasUdhaar = khataMatch.balanceDuePkr > 0.0
                val khataColor = if (hasUdhaar) Color(0xFFD97706) else Color(0xFF059669)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = khataColor.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, khataColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = khataColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isUrdu) {
                                    "کھاتہ: ${khataMatch.name}"
                                } else {
                                    "Khata Linked: ${khataMatch.name}"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = khataColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (hasUdhaar) {
                                if (isUrdu) "بقایا: Rs. ${formatCustomerPkr(khataMatch.balanceDuePkr)}"
                                else "Due: Rs. ${formatCustomerPkr(khataMatch.balanceDuePkr)}"
                            } else {
                                if (isUrdu) "کھاتہ صاف • Rs. ${formatCustomerPkr(khataMatch.totalPurchasedPkr)}"
                                else "Clear • Rs. ${formatCustomerPkr(khataMatch.totalPurchasedPkr)}"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            color = khataColor
                        )
                    }
                }
            }

            // Contact Info + 1-Tap Action Buttons
            if (device.customerPhone.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = device.customerPhone,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(
                                    onClick = onCall,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2563EB)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Phone,
                                            contentDescription = "Call Customer",
                                            tint = Color.White,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onWhatsApp,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF059669)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = "WhatsApp Customer",
                                            tint = Color.White,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onOpenPosBill,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isUrdu) "POS بل بنائیں" else "POS Bill",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (khataMatch == null) {
                                OutlinedButton(
                                    onClick = onAddToKhata,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isUrdu) "کھاتہ میں شامل" else "Add Khata",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (isOutdated) {
                                OutlinedButton(
                                    onClick = onSendUpdate,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color(0xFFD97706)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SystemUpdate,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isUrdu) "اپڈیٹ لنک" else "Send Update",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD97706)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUrdu) "نمبر ابھی سیٹنگز میں درج نہیں ہوا" else "Phone not saved by customer yet",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    if (khataMatch == null) {
                        OutlinedButton(
                            onClick = onAddToKhata,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isUrdu) "کھاتہ شامل" else "Save Device",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Admin CRM Controls (works for ALL customers, including Guests without a phone number)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onEditTagAndNote,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("live_device_tag_btn_${device.deviceId}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isUrdu) {
                            if (device.adminTag.isNotBlank() || device.adminNote.isNotBlank()) "ٹیگ / نوٹ بدلیں" else "VIP ٹیگ / نوٹ"
                        } else {
                            if (device.adminTag.isNotBlank() || device.adminNote.isNotBlank()) "Edit Tag / Note" else "VIP Tag / Note"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onSendDirectOffer,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0F766E),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("live_device_send_offer_${device.deviceId}")
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isUrdu) "آفر بھیجیں" else "Send Offer",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onInspectDevice,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("live_device_inspect_${device.deviceId}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = if (isUrdu) "ڈیوائس آڈٹ تفصیل" else "Inspect Device Telemetry",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminTagNoteDialog(
    device: DeviceInstallationItem,
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var tagInput by remember(device.deviceId) { mutableStateOf(device.adminTag) }
    var noteInput by remember(device.deviceId) { mutableStateOf(device.adminNote) }
    var isSaving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                text = if (isUrdu) "کسٹمر VIP ٹیگ اور پرائیویٹ نوٹ" else "VIP Tag & Private Note",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${device.customerName.ifBlank { device.deviceModel }} • ${device.city}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = if (isUrdu) "فوری ٹیگ منتخب کریں:" else "Quick Tag Presets:",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CustomerTargetedOffersManager.ADMIN_TAG_PRESETS.forEach { preset ->
                        val isSelected = tagInput.equals(preset, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { tagInput = preset },
                            label = {
                                Text(
                                    text = preset.ifBlank { if (isUrdu) "کوئی نہیں" else "Clear" },
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { if (it.length <= 40) tagInput = it },
                    label = { Text(if (isUrdu) "کسٹم ٹیگ (اختیاری)" else "Custom Tag (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_dialog_tag_input")
                )

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { if (it.length <= 300) noteInput = it },
                    label = { Text(if (isUrdu) "پرائیویٹ ایڈمن نوٹ (صرف آپ دیکھیں گے)" else "Private Admin Note (Admin-only)") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tag_dialog_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isSaving = true
                    onSave(tagInput, noteInput)
                },
                enabled = !isSaving,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("tag_dialog_save_btn")
            ) {
                Text(if (isUrdu) "محفوظ کریں" else "Save")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isUrdu) "منسوخ" else "Cancel")
            }
        }
    )
}

@Composable
private fun DirectDeviceOfferDialog(
    device: DeviceInstallationItem,
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onSend: (String, String) -> Unit
) {
    val presets = remember(device.deviceId, device.lastSearchedIc, device.lastQuoteTotalPkr, device.city) {
        CustomerTargetedOffersManager.buildDeviceOfferPresets(device)
    }
    val suggestedTitle = remember(device.deviceId) {
        if (device.lastSearchedIc.isNotBlank()) {
            "Special Rate for ${device.lastSearchedIc}"
        } else {
            "Special Malik IC Offer"
        }
    }
    var titleInput by remember(device.deviceId) { mutableStateOf(suggestedTitle) }
    var messageInput by remember(device.deviceId) { mutableStateOf(device.directOfferText) }
    var isSending by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSending) onDismiss() },
        title = {
            Text(
                text = if (isUrdu) "براہِ راست خصوصی آفر بھیجیں" else "Send Direct In-App Offer",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isUrdu) {
                        "وصول کنندہ: ${device.customerName.ifBlank { device.deviceModel }} (${device.city})"
                    } else {
                        "Target: ${device.customerName.ifBlank { device.deviceModel }} (${device.city})"
                    },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (presets.isNotEmpty()) {
                    Text(
                        text = if (isUrdu) "فوری ٹیمپلیٹ منتخب کریں:" else "Smart Quick Templates:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEachIndexed { idx, preset ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    titleInput = if (isUrdu) preset.titleUr else preset.titleEn
                                    messageInput = if (isUrdu) preset.messageUr else preset.messageEn
                                },
                                label = {
                                    Text(
                                        text = if (isUrdu) preset.labelUr else preset.labelEn,
                                        fontSize = 10.5.sp
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("direct_offer_preset_$idx")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { if (it.length <= 120) titleInput = it },
                    label = { Text(if (isUrdu) "آفر کا عنوان" else "Offer Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("direct_offer_title_input")
                )

                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { if (it.length <= 400) messageInput = it },
                    label = { Text(if (isUrdu) "خصوصی ریٹ یا پیغام لکھیں" else "Special Rate Offer Message") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("direct_offer_message_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isSending = true
                    onSend(titleInput, messageInput)
                },
                enabled = !isSending && messageInput.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("direct_offer_send_btn")
            ) {
                Text(if (isUrdu) "لائیو بھیجیں" else "Send Live Offer")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSending,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isUrdu) "منسوخ" else "Cancel")
            }
        }
    )
}

@Composable
private fun LiveSegmentedCampaignDialog(
    availableCities: List<String>,
    defaultCity: String,
    latestVersionName: String,
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onSend: (targetType: String, targetValue: String, title: String, message: String) -> Unit,
    onDeactivate: () -> Unit
) {
    val cityOptions = remember(availableCities) {
        availableCities.ifEmpty { listOf("Pakpattan", "Lahore", "Karachi", "Multan", "Rawalpindi") }
    }
    var targetType by remember { mutableStateOf("ALL") }
    var targetValue by remember { mutableStateOf(defaultCity) }
    val presets = remember(targetValue, defaultCity, latestVersionName) {
        CustomerTargetedOffersManager.buildBroadcastOfferPresets(
            cityName = targetValue.ifBlank { defaultCity },
            latestVersion = latestVersionName
        )
    }
    var titleInput by remember {
        mutableStateOf(
            if (isUrdu) "آج کا خصوصی منڈی ریٹ بونس!" else "Live Mandi Special Bonus Offer!"
        )
    }
    var messageInput by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!isSending) onDismiss() },
        title = {
            Text(
                text = if (isUrdu) "ٹارگٹڈ لائیو آفر مہم" else "Segmented Offer Campaign",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isUrdu) "کس کو آفر دکھانی ہے؟" else "Select Target Audience:",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val segments = listOf(
                        "ALL" to (if (isUrdu) "تمام کسٹمرز" else "All Users"),
                        "CITY" to (if (isUrdu) "مخصوص شہر" else "By City"),
                        "OUTDATED" to (if (isUrdu) "پرانا ورژن" else "Old Version")
                    )
                    segments.forEach { (key, label) ->
                        val selected = targetType == key
                        FilterChip(
                            selected = selected,
                            onClick = {
                                targetType = key
                                targetValue = when (key) {
                                    "CITY" -> cityOptions.firstOrNull().orEmpty().ifBlank { defaultCity }
                                    "OUTDATED" -> latestVersionName
                                    else -> ""
                                }
                            },
                            label = { Text(label, fontSize = 11.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                if (targetType == "CITY") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cityOptions.forEach { city ->
                            FilterChip(
                                selected = targetValue.equals(city, ignoreCase = true),
                                onClick = { targetValue = city },
                                label = { Text(city, fontSize = 11.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                } else if (targetType == "OUTDATED") {
                    Text(
                        text = if (isUrdu) {
                            "صرف v$latestVersionName سے پرانے ورژن والے صارفین کو نظر آئے گی۔"
                        } else {
                            "Shown only to customers running app version below v$latestVersionName."
                        },
                        fontSize = 11.sp,
                        color = Color(0xFFD97706)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEachIndexed { idx, preset ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                titleInput = if (isUrdu) preset.titleUr else preset.titleEn
                                messageInput = if (isUrdu) preset.messageUr else preset.messageEn
                            },
                            label = {
                                Text(
                                    text = if (isUrdu) preset.labelUr else preset.labelEn,
                                    fontSize = 10.5.sp
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("campaign_preset_$idx")
                        )
                    }
                }

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { if (it.length <= 120) titleInput = it },
                    label = { Text(if (isUrdu) "آفر کا عنوان" else "Campaign Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campaign_title_input")
                )

                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { if (it.length <= 500) messageInput = it },
                    label = { Text(if (isUrdu) "آفر کی تفصیل" else "Campaign Message") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campaign_message_input")
                )

                TextButton(
                    onClick = {
                        isSending = true
                        onDeactivate()
                    },
                    enabled = !isSending,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("campaign_deactivate_btn")
                ) {
                    Text(
                        text = if (isUrdu) "چلتی ہوئی براڈکاسٹ آفر بند کریں" else "Turn Off Current Broadcast Offer",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isSending = true
                    onSend(targetType, targetValue, titleInput, messageInput)
                },
                enabled = !isSending && messageInput.isNotBlank() && titleInput.isNotBlank(),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("campaign_send_confirm_btn")
            ) {
                Text(if (isUrdu) "سب کو بھیجیں" else "Send Campaign")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSending,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isUrdu) "منسوخ" else "Cancel")
            }
        }
    )
}

@Composable
private fun LiveDeviceAuditDialog(
    device: DeviceInstallationItem,
    khataMatch: Customer?,
    isOutdated: Boolean,
    referenceCity: String,
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onCopyId: () -> Unit,
    onCopyPhone: () -> Unit,
    onWhatsApp: () -> Unit,
    onEditTagAndNote: () -> Unit,
    onSendDirectOffer: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val decodedIc = remember(device.lastSearchedIc) {
        if (device.lastSearchedIc.isNotBlank()) IcDecoderEngine.decode(device.lastSearchedIc) else null
    }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = device.customerName.ifBlank { device.deviceModel },
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
                Text(
                    text = "${if (isUrdu) device.leadTier.labelUr else device.leadTier.labelEn} • Score ${device.leadScore}/100",
                    fontSize = 11.5.sp,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "📍 ${device.city} (${CustomerAnalyticsManager.formatDistanceLabel(device.distanceKm, device.city, referenceCity, isUrdu)}) • ${device.deviceModel} • v${device.appVersion}" +
                        if (isOutdated) " (Outdated)" else "",
                    fontSize = 12.sp
                )
                Text(
                    text = "📶 ${device.networkInfo} • ${if (device.isGuestDevice) "Guest Device" else "Signed-In Account"}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (device.lastActiveAt > 0L) {
                    Text(
                        text = "🕒 Last Seen: ${dateFmt.format(Date(device.lastActiveAt))}" +
                            if (device.hasClockSkew) " ⚠️ Server Clock Corrected" else "",
                        fontSize = 11.5.sp
                    )
                }
                if (device.firstSeenAt > 0L) {
                    Text(
                        text = "🗓️ First Install: ${dateFmt.format(Date(device.firstSeenAt))} (${device.sessionCount} visits)",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider()

                Text(
                    text = "📊 Engagement & Intent",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = buildString {
                        append("Screen: ${device.currentScreen.ifBlank { "-" }}")
                        if (device.lastViewedCategory.isNotBlank()) append(" • Category: ${device.lastViewedCategory}")
                        append("\nQuotes: ${device.quotesCount} • Last Lot: Rs. ${device.lastQuoteTotalPkr.toInt()}")
                    },
                    fontSize = 11.5.sp
                )
                if (decodedIc != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF0891B2).copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, Color(0xFF0891B2).copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = "🔍 Last Searched IC: ${device.lastSearchedIc}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0891B2)
                            )
                            Text(
                                text = "${decodedIc.manufacturer} • ${decodedIc.romCapacity} • ${decodedIc.scrapGrade} (~Rs. ${decodedIc.scrapValuePkr.toInt()})",
                                fontSize = 10.5.sp
                            )
                        }
                    }
                }

                if (khataMatch != null) {
                    Text(
                        text = "📒 Khata: ${khataMatch.name} • Udhaar: Rs. ${khataMatch.balanceDuePkr.toInt()}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFD97706)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyId,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy ID", fontSize = 10.5.sp)
                    }
                    if (device.customerPhone.isNotBlank()) {
                        OutlinedButton(
                            onClick = onCopyPhone,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy No.", fontSize = 10.5.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onEditTagAndNote,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(if (isUrdu) "ٹیگ / نوٹ" else "Tag / Note", fontSize = 10.5.sp)
                    }
                    Button(
                        onClick = onSendDirectOffer,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(if (isUrdu) "آفر" else "Direct Offer", fontSize = 10.5.sp)
                    }
                }

                if (device.customerPhone.isNotBlank()) {
                    Button(
                        onClick = onWhatsApp,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isUrdu) "واٹس ایپ رابطہ" else "Message on WhatsApp", fontSize = 11.sp)
                    }
                }

                TextButton(
                    onClick = onRequestDelete,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("audit_delete_device_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isUrdu) "پرانی/ٹیسٹ ڈیوائس حذف کریں" else "Remove Stale / Test Device",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.5.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isUrdu) "بند کریں" else "Close")
            }
        }
    )
}
