package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import com.example.ui.theme.FastMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.AppReleaseCatalog
import com.example.data.model.MandiCity
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import com.example.ui.components.ManageRateAlertsDialog
import com.example.ui.components.RateCardPosterDialog
import com.example.ui.components.SellerPhotoQuoteDialog
import com.example.ui.components.SetRateAlertDialog
import com.example.ui.components.ShareAppInviteDialog
import com.example.ui.components.TrendBadge
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RateDownRed
import com.example.ui.theme.RateUpGreen
import com.example.ui.theme.TextMutedDark
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.RateSortOrder
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.VoiceAnnouncer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatesScreen(
    viewModel: ScrapViewModel,
    onNavigateToCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedCity by viewModel.selectedCity.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val onlyFavorites by viewModel.onlyFavorites.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()
    val showUrduSubtitles by viewModel.showUrduSubtitles.collectAsState()
    val allRatesList by viewModel.allRates.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val announcementText by viewModel.announcementText.collectAsState()
    val isAnnouncementEnabled by viewModel.isAnnouncementEnabled.collectAsState()
    val rateAlerts by viewModel.rateAlerts.collectAsState()
    val triggeredAlerts by viewModel.triggeredAlerts.collectAsState()
    val dismissedAlertBanner by viewModel.dismissedAlertBanner.collectAsState()
    val showWhatsNewBanner by viewModel.showWhatsNewBanner.collectAsState()
    val remoteReleaseConfig by viewModel.remoteReleaseConfig.collectAsState()
    val showRemoteUpdateBanner by viewModel.showRemoteUpdateBanner.collectAsState()
    val activeCustomerOffer by viewModel.activeCustomerOffer.collectAsState()

    val filteredRates = remember(selectedCity, selectedCategory, searchQuery, favorites, onlyFavorites, allRatesList, sortOrder) {
        viewModel.getFilteredRates()
    }
    val activeAlertItemIds = remember(rateAlerts) {
        rateAlerts.filter { it.isActive }.map { it.rateItemId }.toSet()
    }

    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }

    var showSortMenu by remember { mutableStateOf(false) }
    var showCityMenu by remember { mutableStateOf(false) }
    var showAddRateDialog by remember { mutableStateOf(false) }
    var showAdminActionMenu by remember { mutableStateOf(false) }
    var itemToEdit by remember { mutableStateOf<ScrapRateItem?>(null) }
    var showPosterDialog by remember { mutableStateOf(false) }
    var showShareAppDialog by remember { mutableStateOf(false) }
    var showSellerQuoteDialog by remember { mutableStateOf(false) }
    var showAlertsManagerDialog by remember { mutableStateOf(false) }
    var itemForAlert by remember { mutableStateOf<ScrapRateItem?>(null) }

    // Persistent Live Mandi Bulletin Strip (stays visible until user dismisses)
    var isBroadcastVisible by remember(announcementText, isAnnouncementEnabled) {
        mutableStateOf(isAnnouncementEnabled && announcementText.isNotBlank())
    }

    val marketSignal by viewModel.marketSignal.collectAsState()
    var isPullRefreshing by remember { mutableStateOf(false) }

    val pulseStats = remember(allRatesList) {
        val up = allRatesList.count { it.changePkr > 0 }
        val down = allRatesList.count { it.changePkr < 0 }
        val hot = allRatesList.count { it.isHotDemand }
        Triple(up, down, hot)
    }

    PullToRefreshBox(
        isRefreshing = isPullRefreshing,
        onRefresh = {
            coroutineScope.launch {
                isPullRefreshing = true
                viewModel.triggerManualSync(context)
                viewModel.refreshLiveMacroSignals(context, forceNetwork = true)
                delay(550L)
                isPullRefreshing = false
            }
        },
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Dynamic Banners with Fast Transform+Opacity Transitions
            item(key = "top_banners_container", span = { GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Live Remote App Update Banner (Triggered automatically when Admin publishes higher versionCode)
                    AnimatedVisibility(
                        visible = showRemoteUpdateBanner && remoteReleaseConfig.isUpdateAvailable(),
                        enter = FastMotion.fastFadeScaleIn(),
                        exit = FastMotion.fastFadeScaleOut()
                    ) {
                        val accentColor = if (remoteReleaseConfig.isForceUpdate) Color(0xFFF59E0B) else GoldAccent
                        Column {
                            Surface(
                                color = accentColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, accentColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("remote_update_available_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SystemUpdate,
                                        contentDescription = "New App Update Available",
                                        tint = accentColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isUrdu) {
                                                "🚀 نئی اپڈیٹ v${remoteReleaseConfig.latestVersionName} آ چکی ہے!"
                                            } else {
                                                "🚀 New Update v${remoteReleaseConfig.latestVersionName} Available!"
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = remoteReleaseConfig.updateMessage.ifBlank {
                                                if (isUrdu) {
                                                    "نئے ریٹس اور فیچرز کے لیے ابھی اپڈیٹ کریں"
                                                } else {
                                                    "Tap Update to install the latest release"
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Button(
                                        onClick = { viewModel.openRemoteUpdateDialog() },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldPrimary,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("open_remote_update_button")
                                    ) {
                                        Text(
                                            text = if (isUrdu) "اپڈیٹ" else "Update",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (!remoteReleaseConfig.isForceUpdate || isAdminMode) {
                                        IconButton(
                                            onClick = { viewModel.dismissRemoteUpdateBanner(context) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("dismiss_remote_update_banner")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = if (isUrdu) "بند کریں" else "Dismiss Update Notice",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    // In-App Update & Automated Changelog Banner (Feature #7)
                    AnimatedVisibility(
                        visible = showWhatsNewBanner,
                        enter = FastMotion.fastFadeScaleIn(),
                        exit = FastMotion.fastFadeScaleOut()
                    ) {
                        val latest = remember { AppReleaseCatalog.latestRelease() }
                        Column {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("whats_new_update_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "What's New",
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isUrdu) {
                                                "✨ نئی اپڈیٹ v${BuildConfig.VERSION_NAME} (بلڈ ${BuildConfig.VERSION_CODE})"
                                            } else {
                                                "✨ Updated to v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = if (isUrdu) latest.titleUr else latest.titleEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    TextButton(
                                        onClick = { viewModel.openChangelogDialog() },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("open_whats_new_button")
                                    ) {
                                        Text(
                                            text = if (isUrdu) "تفصیل" else "What's New",
                                            color = EmeraldPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.dismissWhatsNewBanner(context) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("dismiss_whats_new_banner")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = if (isUrdu) "بند کریں" else "Dismiss Update Banner",
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    // Targeted Special Rate Offer Banner (sent from Admin Live Customers)
                    AnimatedVisibility(
                        visible = activeCustomerOffer != null,
                        enter = FastMotion.fastFadeScaleIn(),
                        exit = FastMotion.fastFadeScaleOut()
                    ) {
                        activeCustomerOffer?.let { offer ->
                            val isDirectPersonal = offer.targetType.equals("DEVICE", ignoreCase = true)
                            val accentBg = if (isDirectPersonal) Color(0xFFD97706) else Color(0xFF0284C7)
                            Column {
                                Surface(
                                    color = accentBg.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.2.dp, accentBg.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("targeted_customer_offer_banner")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Special Dealer Offer",
                                            tint = accentBg,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isDirectPersonal) {
                                                    if (isUrdu) "⭐ آپ کے لیے خاص آفر: ${offer.title}" else "⭐ PERSONAL OFFER: ${offer.title}"
                                                } else {
                                                    "🎯 ${offer.title}"
                                                },
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                                color = accentBg,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = offer.message,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Button(
                                            onClick = { viewModel.replyTargetedOfferWhatsApp(context, offer) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF16A34A),
                                                contentColor = Color.White
                                            ),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("targeted_offer_reply_btn")
                                        ) {
                                            Text(
                                                text = if (isUrdu) "رابطہ" else "Accept",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.dismissTargetedCustomerOffer(context, offer) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("dismiss_targeted_offer_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = if (isUrdu) "بند کریں" else "Dismiss Offer",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }

                    // Persistent Live Mandi Bulletin & Urgent Buying Strip
                    AnimatedVisibility(
                        visible = isBroadcastVisible && announcementText.isNotBlank(),
                        enter = FastMotion.fastFadeScaleIn(),
                        exit = FastMotion.fastFadeScaleOut()
                    ) {
                        Column {
                            Surface(
                                color = EmeraldPrimary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("broadcast_announcement_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Campaign,
                                        contentDescription = "Live Mandi Bulletin",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isUrdu) "📢 لائیو منڈی بلیٹن" else "📢 MANDI BULLETIN",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFFEF08A)
                                        )
                                        Text(
                                            text = announcementText,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    TextButton(
                                        onClick = { showSellerQuoteDialog = true },
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("bulletin_whatsapp_cta")
                                    ) {
                                        Text(
                                            text = if (isUrdu) "مال بیچیں" else "Sell Lot",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFEF08A)
                                        )
                                    }
                                    IconButton(
                                        onClick = { isBroadcastVisible = false },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("dismiss_broadcast_bulletin")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Dismiss Bulletin",
                                            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    // Triggered Rate Target Alert Banner (Feature 5)
                    AnimatedVisibility(
                        visible = triggeredAlerts.isNotEmpty() && !dismissedAlertBanner,
                        enter = FastMotion.fastFadeScaleIn(),
                        exit = FastMotion.fastFadeScaleOut()
                    ) {
                        triggeredAlerts.firstOrNull()?.let { topAlert ->
                            Column {
                                Surface(
                                    color = GoldAccent.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("triggered_rate_alert_banner")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = "Target Rate Hit",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "🎯 ${topAlert.rule.itemName} hit Rs. ${topAlert.currentPricePkr.toInt()}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (triggeredAlerts.size > 1) "+${triggeredAlerts.size - 1} more alert(s) ready" else "Target Rs. ${topAlert.rule.targetPricePkr.toInt()} reached!",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        TextButton(
                                            onClick = { viewModel.bookTriggeredAlertWhatsApp(context, topAlert) },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("book_triggered_alert_button")
                                        ) {
                                            Text("Book Deal", color = EmeraldPrimary, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                                        }
                                        IconButton(
                                            onClick = { viewModel.dismissTriggeredAlertBanner() },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Close, contentDescription = "Dismiss Alert", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }

            // Compact Live Mandi Pulse Strip
            item(key = "mandi_pulse_strip", span = { GridItemSpan(maxLineSpan) }) {
                val (upCount, downCount, hotCount) = pulseStats
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rates_market_pulse_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.navigateToTrends(selectedCategory) }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = EmeraldPrimary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = marketSignal.outlook.shortBadge,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = EmeraldPrimary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "$upCount▲  $downCount▼  •  🔥$hotCount",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val macroUsd = marketSignal.macroQuote.usdPkrRate?.let { "USD Rs.${"%.1f".format(it)}" } ?: "Pakpattan Live"
                            Text(
                                text = if (isUrdu) "$macroUsd • ${selectedCity.cityName} منڈی" else "$macroUsd • ${selectedCity.cityName} Mandi",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF0284C7).copy(alpha = 0.12f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.setTab(AppTab.IC_CHECKER) }
                                    .testTag("pulse_quick_ic_scan_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Memory,
                                        contentDescription = "IC Checker",
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isUrdu) "آئی سی" else "IC Scan",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0284C7)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    coroutineScope.launch {
                                        isPullRefreshing = true
                                        viewModel.triggerManualSync(context)
                                        viewModel.refreshLiveMacroSignals(context, forceNetwork = true)
                                        delay(450L)
                                        isPullRefreshing = false
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pulse_manual_refresh_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Sync Live Rates",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Search Bar + Favorites + Admin Quick Button + Sort
            item(key = "search_and_controls", span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = {
                            Text(
                                text = if (isUrdu) "موبائل کباڑ، آئی سی و پرزہ جات تلاش کریں..." else "Search ICs, boards, scrap...",
                                fontSize = 12.sp,
                                color = TextMutedDark
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear", tint = TextMutedDark)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = GlassCardBg,
                            unfocusedContainerColor = GlassCardBg,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedIndicatorColor = CyberCyan,
                            unfocusedIndicatorColor = GlassCardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("rates_search_input")
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    // Favorites Toggle Button
                    IconButton(
                        onClick = { viewModel.toggleFavoritesFilter() },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (onlyFavorites) EmeraldPrimary else GlassCardBg)
                            .border(
                                1.dp,
                                if (onlyFavorites) EmeraldPrimary else GlassCardBorder,
                                RoundedCornerShape(12.dp)
                            )
                            .testTag("favorites_filter_button")
                    ) {
                        Icon(
                            imageVector = if (onlyFavorites) Icons.Default.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favorites",
                            tint = if (onlyFavorites) Color.White else TextMutedDark
                        )
                    }

                    if (isAdminMode) {
                        Spacer(modifier = Modifier.width(6.dp))

                        // Admin Rate Update Mode Button (Visible only when Admin is signed in)
                        Box {
                            IconButton(
                                onClick = { showAdminActionMenu = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldPrimary)
                                    .border(1.dp, EmeraldPrimary, RoundedCornerShape(12.dp))
                                    .testTag("admin_rate_edit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LockOpen,
                                    contentDescription = "Dealer Rate Editor",
                                    tint = Color.White
                                )
                            }

                            DropdownMenu(
                                expanded = showAdminActionMenu,
                                onDismissRequest = { showAdminActionMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Admin Control Center (ایڈمن سیٹنگز)") },
                                    leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, tint = EmeraldPrimary) },
                                    onClick = {
                                        showAdminActionMenu = false
                                        viewModel.navigateToAdminPanel()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Add New Scrap Item (نیا آئٹم)") },
                                    leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, tint = EmeraldPrimary) },
                                    onClick = {
                                        showAdminActionMenu = false
                                        showAddRateDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Sign Out & Lock Admin (لاگ آؤٹ کریں)") },
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = RateDownRed) },
                                    onClick = {
                                        showAdminActionMenu = false
                                        viewModel.lockAdminMode(context, credentialManager, coroutineScope)
                                        Toast.makeText(context, "Admin signed out & locked.", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Sort Menu Button
                    Box {
                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassCardBg)
                                .border(1.dp, GlassCardBorder, RoundedCornerShape(12.dp))
                                .testTag("sort_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Sort",
                                tint = CyberCyan
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Default Mandi Order") },
                                onClick = {
                                    viewModel.setSortOrder(RateSortOrder.DEFAULT)
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Price: High to Low") },
                                onClick = {
                                    viewModel.setSortOrder(RateSortOrder.PRICE_HIGH_LOW)
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Price: Low to High") },
                                onClick = {
                                    viewModel.setSortOrder(RateSortOrder.PRICE_LOW_HIGH)
                                    showSortMenu = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Biggest Price Gain Today") },
                                onClick = {
                                    viewModel.setSortOrder(RateSortOrder.BIGGEST_GAIN)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // Quick Category Chips + City Selector
            item(key = "category_and_city_bar", span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // City Dropdown Chip
                    Box {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = GlassCardBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, NeonMint.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showCityMenu = true }
                                .testTag("mandi_city_selector_bar")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = NeonMint,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = selectedCity.cityName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = PureWhite
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showCityMenu,
                            onDismissRequest = { showCityMenu = false }
                        ) {
                            MandiCity.values().forEach { city ->
                                DropdownMenuItem(
                                    text = { Text("${city.cityName} Mandi (${city.marketName})") },
                                    onClick = {
                                        viewModel.setCity(city)
                                        showCityMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Live Firestore Cloud Rates Chip
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF0F172A),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { viewModel.setTab(AppTab.FIRESTORE_RATES) }
                            .testTag("chip_firestore_cloud_rates")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUrdu) "⚡ کلاؤڈ ریٹس" else "⚡ Cloud Firestore",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    // Feature 3 (v2.8): Seller Board Photo + Instant Quote Chip
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GoldAccent.copy(alpha = 0.16f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showSellerQuoteDialog = true }
                            .testTag("open_seller_photo_quote_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Send Board Photo and Quote",
                                tint = GoldAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUrdu) "📸 تصویر و کوٹ" else "📸 Sell Photo",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                color = PureWhite
                            )
                        }
                    }

                    // Feature 1: WhatsApp Rate Card Poster Chip
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GlassCardBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showPosterDialog = true }
                            .testTag("open_rate_poster_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Share Rate Card Poster",
                                tint = CyberCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUrdu) "🖼️ ریٹ کارڈ" else "🖼️ Rate Card",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                color = PureWhite
                            )
                        }
                    }

                    // Viral Reach: Share App & QR Invite Chip
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GlassCardBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonMint.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showShareAppDialog = true }
                            .testTag("open_share_app_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = "Share App QR Invite",
                                tint = NeonMint,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUrdu) "📲 ایپ شیئر" else "📲 Share App",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                color = PureWhite
                            )
                        }
                    }

                    // Feature 5: Customer Rate Target Alerts Watchlist Chip
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (triggeredAlerts.isNotEmpty()) GoldAccent.copy(alpha = 0.22f) else GlassCardBg,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (triggeredAlerts.isNotEmpty()) GoldAccent else GlassCardBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showAlertsManagerDialog = true }
                            .testTag("open_rate_alerts_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (triggeredAlerts.isNotEmpty()) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                contentDescription = "Rate Target Alerts",
                                tint = GoldAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUrdu) "🔔 الرٹس (${rateAlerts.size})" else "🔔 Alerts (${rateAlerts.size})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                                color = PureWhite
                            )
                        }
                    }

                    ScrapCategory.values().forEach { category ->
                        val isSelected = category == selectedCategory
                        val pillBg by animateColorAsState(
                            targetValue = if (isSelected) NeonMint.copy(alpha = 0.2f) else GlassCardBg,
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "cat_pill_bg_${category.name}"
                        )
                        val pillBorder by animateColorAsState(
                            targetValue = if (isSelected) NeonMint else GlassCardBorder,
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "cat_pill_border_${category.name}"
                        )
                        val pillTextColor by animateColorAsState(
                            targetValue = if (isSelected) NeonMint else PureWhite,
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "cat_pill_text_${category.name}"
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = pillBg,
                            border = androidx.compose.foundation.BorderStroke(1.dp, pillBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { viewModel.setCategory(category) }
                                .testTag("category_pill_${category.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = category.iconEmoji, fontSize = 13.sp)
                                Text(
                                    text = if (isUrdu) category.urduName else category.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    ),
                                    color = pillTextColor
                                )
                            }
                        }
                    }
                }
            }

            // 8. Filtered Rates Items
            if (filteredRates.isEmpty()) {
                item(key = "empty_rates", span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No scrap items matching your search or filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMutedDark
                        )
                    }
                }
            } else {
                items(filteredRates, key = { it.id }) { item ->
                    RateItemCard(
                        item = item,
                        isAdminMode = isAdminMode,
                        isFavorite = favorites.contains(item.id),
                        hasActiveAlert = activeAlertItemIds.contains(item.id),
                        onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                        onSetAlert = { itemForAlert = item },
                        onAddToCalc = {
                            viewModel.addRateToLot(item, 1.0)
                            onNavigateToCalculator()
                        },
                        onInquire = {
                            val msg = "Salam Ali Malik bhai (Malik IC),\n\nI want to sell/inquire about: *${item.name}* (${item.urduName}). Current listed rate: Rs. ${item.pricePkr.toInt()} per ${item.unit}. Please let me know your latest bulk lot quote."
                            viewModel.contactAliMalikWhatsApp(context, msg)
                        },
                        onEditRate = {
                            itemToEdit = item
                        },
                        onViewTrend = {
                            viewModel.navigateToTrends(item.category)
                        },
                        onSpeakRate = {
                            VoiceAnnouncer.speakScrapRate(context, item, selectedCity.cityName, isUrdu)
                        },
                        modifier = Modifier.animateItem(
                            fadeInSpec = tween(140, easing = EaseOut),
                            fadeOutSpec = tween(120, easing = EaseOut),
                            placementSpec = FastMotion.placementSpring()
                        )
                    )
                }
            }

            item(key = "rates_bottom_spacer", span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(90.dp))
            }
        }
    }

    if (showPosterDialog) {
        RateCardPosterDialog(
            viewModel = viewModel,
            onDismiss = { showPosterDialog = false }
        )
    }

    if (showShareAppDialog) {
        ShareAppInviteDialog(
            viewModel = viewModel,
            onDismiss = { showShareAppDialog = false }
        )
    }

    if (showSellerQuoteDialog) {
        SellerPhotoQuoteDialog(
            viewModel = viewModel,
            onDismiss = { showSellerQuoteDialog = false }
        )
    }

    if (showAlertsManagerDialog) {
        ManageRateAlertsDialog(
            viewModel = viewModel,
            onDismiss = { showAlertsManagerDialog = false }
        )
    }

    itemForAlert?.let { targetItem ->
        SetRateAlertDialog(
            item = targetItem,
            isUrdu = isUrdu,
            onConfirm = { targetPrice, above ->
                viewModel.addRateAlertRule(context, targetItem, targetPrice, above)
                Toast.makeText(context, "Alert saved for ${targetItem.name}!", Toast.LENGTH_SHORT).show()
                itemForAlert = null
            },
            onDismiss = { itemForAlert = null }
        )
    }

    // Edit Scrap Rate Dialog
    itemToEdit?.let { targetItem ->
        var editPrice by remember(targetItem) { mutableStateOf(targetItem.pricePkr.toInt().toString()) }
        var editChange by remember(targetItem) { mutableStateOf(targetItem.changePkr.toInt().toString()) }
        var editLow by remember(targetItem) { mutableStateOf(targetItem.lowRangePkr.toInt().toString()) }
        var editHigh by remember(targetItem) { mutableStateOf(targetItem.highRangePkr.toInt().toString()) }

        AlertDialog(
            onDismissRequest = { itemToEdit = null },
            title = {
                Column {
                    Text(
                        text = "Update Rate / ریٹ تبدیل کریں",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = targetItem.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Set new purchasing price per ${targetItem.unit}:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = editPrice,
                        onValueChange = { editPrice = it },
                        label = { Text("New Rate (PKR per ${targetItem.unit})") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_rate_price_field")
                    )

                    // Quick +/- stepper chips for fast daily adjustments
                    Text(
                        text = "Quick Adjust:",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(-50, -20, -10, 10, 20, 50, 100).forEach { delta ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (delta > 0) RateUpGreen.copy(alpha = 0.15f) else RateDownRed.copy(alpha = 0.15f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val cur = editPrice.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: targetItem.pricePkr
                                        val updated = maxOf(10.0, cur + delta).coerceAtMost(100_000_000.0)
                                        editPrice = updated.toInt().toString()
                                        editChange = delta.toString()
                                    }
                            ) {
                                Text(
                                    text = if (delta > 0) "+$delta" else "$delta",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (delta > 0) RateUpGreen else RateDownRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editChange,
                            onValueChange = { editChange = it },
                            label = { Text("Today's +/-") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editLow,
                            onValueChange = { editLow = it },
                            label = { Text("Low Range") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editHigh,
                            onValueChange = { editHigh = it },
                            label = { Text("High Range") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rawP = editPrice.toDoubleOrNull()
                        if (rawP == null || !rawP.isFinite() || rawP <= 0.0 || rawP > 100_000_000.0) {
                            Toast.makeText(context, "Please enter a valid positive rate in PKR", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val newC = (editChange.toDoubleOrNull()?.takeIf { it.isFinite() } ?: targetItem.changePkr).coerceIn(-10_000_000.0, 10_000_000.0)
                        val newL = (editLow.toDoubleOrNull()?.takeIf { it.isFinite() } ?: targetItem.lowRangePkr).coerceIn(0.0, 100_000_000.0)
                        val newH = (editHigh.toDoubleOrNull()?.takeIf { it.isFinite() } ?: targetItem.highRangePkr).coerceIn(newL, 100_000_000.0)
                        viewModel.updateRateItem(targetItem.id, rawP, newC, newL, newH)
                        Toast.makeText(context, "${targetItem.name} rate updated to Rs. ${rawP.toInt()} PKR!", Toast.LENGTH_SHORT).show()
                        itemToEdit = null
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("save_rate_button")
                ) {
                    Text("Save Rate")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { itemToEdit = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add New Scrap Item Dialog
    if (showAddRateDialog) {
        var newName by remember { mutableStateOf("") }
        var newUrduName by remember { mutableStateOf("") }
        var newPrice by remember { mutableStateOf("") }
        var newUnit by remember { mutableStateOf("Piece") }
        var newCategory by remember { mutableStateOf(ScrapCategory.MOBILES) }
        var newGrade by remember { mutableStateOf("Grade A") }
        var newDesc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddRateDialog = false },
            title = { Text("Add New Scrap Item / نیا آئٹم شامل کریں") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Select Category (کیٹیگری منتخب کریں):",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ScrapCategory.values().filter { it != ScrapCategory.ALL }.forEach { cat ->
                            FilterChip(
                                selected = cat == newCategory,
                                onClick = { newCategory = cat },
                                label = { Text("${cat.iconEmoji} ${cat.displayName}", fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Item Name (English)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newUrduName,
                        onValueChange = { newUrduName = it },
                        label = { Text("Urdu Name (نام اردو میں)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newPrice,
                            onValueChange = { newPrice = it },
                            label = { Text("Price (PKR)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = newUnit,
                            onValueChange = { newUnit = it },
                            label = { Text("Unit (Piece/KG)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = newGrade,
                        onValueChange = { newGrade = it },
                        label = { Text("Scrap Grade (e.g. Grade A+)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDesc,
                        onValueChange = { newDesc = it },
                        label = { Text("Description / Details") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rawP = newPrice.toDoubleOrNull()
                        if (rawP == null || !rawP.isFinite() || rawP <= 0.0 || rawP > 100_000_000.0) {
                            Toast.makeText(context, "Please enter a valid positive price in PKR", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val p = rawP
                        val nameStr = if (newName.isNotBlank()) newName.trim().take(120) else "Custom Board"
                        val urduStr = if (newUrduName.isNotBlank()) newUrduName.trim().take(120) else "نیا کباڑ بورڈ"
                        viewModel.addNewScrapRateItem(
                            name = nameStr,
                            urduName = urduStr,
                            category = newCategory,
                            pricePkr = p,
                            unit = newUnit.trim().ifBlank { "Piece" }.take(32),
                            changePkr = 0.0,
                            lowRangePkr = p * 0.9,
                            highRangePkr = p * 1.1,
                            grade = newGrade.trim().take(60),
                            description = if (newDesc.isNotBlank()) newDesc.trim().take(500) else "Freshly added scrap item by dealer."
                        )
                        Toast.makeText(context, "$nameStr added successfully to rates!", Toast.LENGTH_SHORT).show()
                        showAddRateDialog = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Add Item")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showAddRateDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun RateItemCard(
    item: ScrapRateItem,
    isAdminMode: Boolean,
    isFavorite: Boolean,
    hasActiveAlert: Boolean = false,
    onToggleFavorite: () -> Unit,
    onSetAlert: () -> Unit = {},
    onAddToCalc: () -> Unit,
    onInquire: () -> Unit,
    onEditRate: () -> Unit,
    onViewTrend: () -> Unit = {},
    onSpeakRate: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val alertTint by animateColorAsState(
        targetValue = if (hasActiveAlert) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = FastMotion.easeOutEnter(140),
        label = "rate_alert_tint"
    )
    val favTint by animateColorAsState(
        targetValue = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = FastMotion.easeOutEnter(140),
        label = "rate_fav_tint"
    )
    val favScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.18f else 1.0f,
        animationSpec = FastMotion.microBounceSpring(),
        label = "rate_fav_scale"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = GlassCardBg.copy(alpha = 0.85f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, GlassCardBorder, RoundedCornerShape(16.dp))
            .testTag("rate_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Header Row: Item Name, Urdu Name, Favorite Star
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (item.isHotDemand) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = "HOT DEMAND",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.urduName,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSetAlert,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("set_alert_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (hasActiveAlert) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                            contentDescription = "Set Target Rate Alert",
                            tint = alertTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onSpeakRate,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("speak_rate_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Announce Rate Aloud",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                            contentDescription = "Favorite",
                            tint = favTint,
                            modifier = Modifier.graphicsLayer {
                                scaleX = favScale
                                scaleY = favScale
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Pricing and Trend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "Rs. ${item.pricePkr.toInt()}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Black,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "/ ${item.unit}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TrendBadge(changePkr = item.changePkr)

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onViewTrend() }
                            .testTag("card_trend_btn_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("📈", fontSize = 10.sp)
                            Text(
                                text = "30D",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Range and Grade details (Clean minimal row)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Range: Rs. ${item.lowRangePkr.toInt()} - ${item.highRangePkr.toInt()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${item.category.iconEmoji} ${item.category.displayName}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = item.purityOrGrade,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isAdminMode) {
                    Button(
                        onClick = onEditRate,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_rate_btn_${item.id}")
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit Rate", color = MaterialTheme.colorScheme.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onAddToCalc,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_to_calc_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add to Calc", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onInquire,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("inquire_dealer_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sell to Malik", color = MaterialTheme.colorScheme.onPrimary, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun MarketStatusGaugeHero(
    mandiName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GlassCardBg.copy(alpha = 0.6f),
        shape = RoundedCornerShape(22.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassCardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Metric: STORAGE / MANDI TREND
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "MANDI TREND",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.sp
                    ),
                    color = TextMutedDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "+2.8%",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    ),
                    color = NeonMagenta
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(NeonMagenta)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Bullish Today",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = TextMutedDark
                )
            }

            // Center: Fast & Lightweight IC Status Gauge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(118.dp)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F172A))
                    .border(2.dp, NeonMint.copy(alpha = 0.6f), CircleShape)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = NeonMint,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "MALIK IC",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "READY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 8.5.sp,
                            letterSpacing = 1.sp
                        ),
                        color = CyberCyan
                    )
                }
            }

            // Right Metric: LAST AUDIT / LAST SYNC
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "LAST SYNC",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.sp
                    ),
                    color = TextMutedDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "LIVE",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = CyberCyan
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(CyberCyan)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Direct Cloud",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = TextMutedDark
                )
            }
        }
    }
}

@Composable
fun SecurityCapsuleBanner(modifier: Modifier = Modifier) {
    Surface(
        color = GlassCardBg.copy(alpha = 0.7f),
        shape = RoundedCornerShape(30.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassCardBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(NeonMint)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = NeonMint,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "All rates verified • Direct Mandi purchase • Zero commission",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = TextMutedDark
            )
        }
    }
}

@Composable
fun QuickScrapCategoriesGrid(
    onSelectCategory: (ScrapCategory) -> Unit,
    onNavigateToDecoder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "QUICK SCRAP DIRECTORY",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp,
                fontSize = 11.sp
            ),
            color = TextMutedDark,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Row 1 (3 items)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickCategoryGlassCard(
                title = "Mobile Boards",
                subtitle = "4G & 5G Scrap",
                icon = Icons.Default.PhoneAndroid,
                accentColor = NeonPurple,
                modifier = Modifier.weight(1f),
                onClick = { onSelectCategory(ScrapCategory.MOBILES) }
            )
            QuickCategoryGlassCard(
                title = "Memory ICs",
                subtitle = "eMMC & UFS",
                icon = Icons.Default.Memory,
                accentColor = NeonMagenta,
                modifier = Modifier.weight(1f),
                onClick = { onSelectCategory(ScrapCategory.RAM) }
            )
            QuickCategoryGlassCard(
                title = "Keypad Scrap",
                subtitle = "Gold Purity",
                icon = Icons.Default.Layers,
                accentColor = NeonMint,
                modifier = Modifier.weight(1f),
                onClick = { onSelectCategory(ScrapCategory.MOBILES) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 2 (3 items)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickCategoryGlassCard(
                title = "Laptops & SSD",
                subtitle = "Motherboards",
                icon = Icons.Default.Laptop,
                accentColor = NeonBlue,
                modifier = Modifier.weight(1f),
                onClick = { onSelectCategory(ScrapCategory.LAPTOPS) }
            )
            QuickCategoryGlassCard(
                title = "CPU Ceramics",
                subtitle = "Gold Pin Scrap",
                icon = Icons.Default.Bolt,
                accentColor = GoldAccent,
                modifier = Modifier.weight(1f),
                onClick = { onSelectCategory(ScrapCategory.CPU) }
            )
            QuickCategoryGlassCard(
                title = "IC Decoder",
                subtitle = "Laser Scanner",
                icon = Icons.Default.CameraAlt,
                accentColor = CyberCyan,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToDecoder
            )
        }
    }
}

@Composable
fun QuickCategoryGlassCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = GlassCardBg.copy(alpha = 0.75f),
        shape = RoundedCornerShape(18.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.18f))
                    .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                ),
                color = PureWhite,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = TextMutedDark,
                maxLines = 1
            )
        }
    }
}

@Composable
fun OrBrowseDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(GlassCardBorder)
        )
        Text(
            text = "OR BROWSE ALL RATES",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.5.sp,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            ),
            color = TextMutedDark,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(GlassCardBorder)
        )
    }
}

@Composable
fun MandiDirectoryBar(
    selectedCity: MandiCity,
    onCityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "MANDI DIRECTORY",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp,
                fontSize = 11.sp
            ),
            color = TextMutedDark,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Surface(
            color = GlassCardBg.copy(alpha = 0.85f),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = TextMutedDark,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = ".../Mandi/",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontSize = 13.sp
                    ),
                    color = TextMutedDark
                )
                Text(
                    text = selectedCity.cityName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = PureWhite,
                    modifier = Modifier
                        .clickable(onClick = onCityClick)
                        .testTag("directory_city_selector")
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                    onClick = onCityClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Switch City Mandi",
                        tint = CyberCyan
                    )
                }
            }
        }
    }
}



