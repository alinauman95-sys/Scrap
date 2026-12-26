package com.example.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import com.example.ui.theme.FastMotion
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.repository.PreferencesManager
import com.example.ui.components.AppHeader
import com.example.ui.components.ChangelogDialog
import com.example.ui.components.RemoteUpdateDialog
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.AdminAuthDialog
import com.example.ui.screens.AdminCustomizationScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.FirestoreDailyScrapRatesScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.IcCheckerScreen
import com.example.ui.screens.MalikIcScreen
import com.example.ui.screens.RatesScreen
import com.example.ui.screens.TrendsScreen
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonMint
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.RateAlertNotifier

@Composable
fun MainScreen(
    viewModel: ScrapViewModel,
    modifier: Modifier = Modifier
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val lotItems by viewModel.lotItems.collectAsStateWithLifecycle()
    val trendSelectedCategory by viewModel.trendSelectedCategory.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val isUrdu by viewModel.isUrdu.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val showSettingsSheet by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
    val showAdminAuthDialog by viewModel.showAdminAuthDialog.collectAsStateWithLifecycle()
    val showChangelogDialog by viewModel.showChangelogDialog.collectAsStateWithLifecycle()
    val remoteReleaseConfig by viewModel.remoteReleaseConfig.collectAsStateWithLifecycle()
    val showRemoteUpdateDialog by viewModel.showRemoteUpdateDialog.collectAsStateWithLifecycle()
    val isRecheckingRemoteUpdate by viewModel.isRecheckingRemoteUpdate.collectAsStateWithLifecycle()
    val isPosFocusMode by viewModel.isPosFocusMode.collectAsStateWithLifecycle()
    val isInAppFloatingBubbleEnabled by viewModel.isInAppFloatingBubbleEnabled.collectAsStateWithLifecycle()
    val hideNavForPosFocus = currentTab == AppTab.CALCULATOR && isPosFocusMode

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        PreferencesManager.setHasAskedNotificationPermission(context, true)
        viewModel.recordAppLaunch(context)
    }

    // Prompt Android 13+ notification permission once cleanly after the first frame settles
    LaunchedEffect(Unit) {
        val isRobolectric = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
        if (!isRobolectric &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !RateAlertNotifier.hasNotificationPermission(context) &&
            !PreferencesManager.hasAskedNotificationPermission(context)
        ) {
            kotlinx.coroutines.delay(900L)
            if (!RateAlertNotifier.hasNotificationPermission(context) &&
                !PreferencesManager.hasAskedNotificationPermission(context)
            ) {
                PreferencesManager.setHasAskedNotificationPermission(context, true)
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Keep live customer heartbeat & OS notification status fresh when app resumes from background
    DisposableEffect(lifecycleOwner) {
        var isFirstResume = true
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (isFirstResume) {
                    isFirstResume = false
                    return@LifecycleEventObserver
                }
                viewModel.recordAppLaunch(context)
                viewModel.recheckRemoteAppUpdate(context, silent = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle Android system back button: return to Rates tab if on sub-screen
    BackHandler(enabled = currentTab != AppTab.RATES) {
        viewModel.setTab(AppTab.RATES)
    }

    // Settings & Customization Modal BottomSheet
    if (showSettingsSheet) {
        SettingsBottomSheet(viewModel = viewModel)
    }

    // Automated Changelog / What's New Dialog
    if (showChangelogDialog) {
        ChangelogDialog(
            isUrdu = isUrdu,
            isDarkMode = isDarkMode,
            onDismiss = { viewModel.dismissChangelogDialog(context) }
        )
    }

    // Live Remote App Update Dialog (when Admin publishes a newer versionCode to Firestore)
    if (showRemoteUpdateDialog && remoteReleaseConfig.isUpdateAvailable() && !showAdminAuthDialog) {
        RemoteUpdateDialog(
            config = remoteReleaseConfig,
            isUrdu = isUrdu,
            isDarkMode = isDarkMode,
            canDismiss = !remoteReleaseConfig.isForceUpdate || isAdminMode,
            onUpdateNow = { viewModel.launchAppUpdate(context) },
            onDismiss = { viewModel.dismissRemoteUpdateDialog() },
            isRechecking = isRecheckingRemoteUpdate,
            onRecheckUpdate = { viewModel.recheckRemoteAppUpdate(context, silent = false) },
            onAdminUnlock = { viewModel.requestAdminAccess {} }
        )
    }

    // Admin Panel Google Sign-In Dialog (only shown when Admin actions are requested)
    if (showAdminAuthDialog) {
        AdminAuthDialog(
            viewModel = viewModel,
            isDarkMode = isDarkMode,
            isUrdu = isUrdu
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 600.dp

        Scaffold(
            topBar = {
                AppHeader(viewModel = viewModel)
            },
            bottomBar = {
                if (!isExpandedWidth && !hideNavForPosFocus) {
                    Surface(
                color = if (isDarkMode) Color(0xFF0C1219) else Color.White,
                shadowElevation = if (isDarkMode) 12.dp else 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .heightIn(min = 74.dp)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Scrap Rates Tab
                        BottomNavItem(
                            title = if (isUrdu) "ریٹس" else "Rates",
                            icon = Icons.Default.CurrencyExchange,
                            isSelected = currentTab == AppTab.RATES,
                            isDarkMode = isDarkMode,
                            onClick = { viewModel.setTab(AppTab.RATES) },
                            tag = "nav_rates"
                        )

                    // 2. 30D Price Trends Tab
                    BottomNavItem(
                        title = if (isUrdu) "ٹرینڈز" else "30D Trends",
                        icon = Icons.AutoMirrored.Filled.TrendingUp,
                        isSelected = currentTab == AppTab.TRENDS,
                        isDarkMode = isDarkMode,
                        onClick = { viewModel.setTab(AppTab.TRENDS) },
                        tag = "nav_trends"
                    )

                    // 3. Center Glowing Floating Button
                    val isCalcSelected = currentTab == AppTab.CALCULATOR
                    val fabScale by animateFloatAsState(
                        targetValue = if (isCalcSelected) 1.08f else 1.0f,
                        animationSpec = FastMotion.microBounceSpring(),
                        label = "calc_fab_scale"
                    )
                    val fabShadow = if (isCalcSelected) 10.dp else 6.dp
                    val fabLabelColor by animateColorAsState(
                        targetValue = if (isCalcSelected) EmeraldPrimary else Color(0xFF64748B),
                        animationSpec = FastMotion.easeOutEnter(),
                        label = "calc_fab_label_color"
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(y = (-2).dp)
                            .testTag("nav_calculator_fab")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable(onClick = { viewModel.setTab(AppTab.CALCULATOR) })
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .graphicsLayer {
                                        scaleX = fabScale
                                        scaleY = fabScale
                                    }
                                    .shadow(elevation = fabShadow, shape = CircleShape, spotColor = EmeraldPrimary)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF10B981), Color(0xFF047857))
                                        )
                                    )
                                    .border(
                                        width = if (isCalcSelected) 2.dp else 1.dp,
                                        color = Color.White.copy(alpha = if (isCalcSelected) 0.9f else 0.45f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                BadgedBox(
                                    badge = {
                                        androidx.compose.animation.AnimatedVisibility(
                                            visible = lotItems.isNotEmpty(),
                                            enter = FastMotion.fastFadeScaleIn(initialScale = 0.78f, durationMillis = 150),
                                            exit = FastMotion.fastFadeScaleOut(targetScale = 0.78f, durationMillis = 120)
                                        ) {
                                            Badge(
                                                containerColor = Color(0xFFEF4444),
                                                contentColor = Color.White
                                            ) {
                                                Text(
                                                    text = lotItems.size.toString(),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Calculate,
                                        contentDescription = "Lot Calculator",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isUrdu) "لاٹ حساب" else "Lot Calc",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = fabLabelColor,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(top = 3.dp)
                            )
                        }
                    }

                    // 4. IC Checker Tab
                    BottomNavItem(
                        title = if (isUrdu) "آئی سی چیکر" else "IC Decoder",
                        icon = Icons.Default.Memory,
                        isSelected = currentTab == AppTab.IC_CHECKER,
                        isDarkMode = isDarkMode,
                        onClick = { viewModel.setTab(AppTab.IC_CHECKER) },
                        tag = "nav_ic_checker"
                    )

                    // 5. Malik IC or Admin Tab (scoped badge collection prevents whole-Scaffold recompositions)
                    if (isAdminMode) {
                        val analytics by viewModel.customerAnalytics.collectAsStateWithLifecycle()
                        BottomNavItem(
                            title = if (isUrdu) "ایڈمن" else "Admin",
                            icon = Icons.Default.AdminPanelSettings,
                            isSelected = currentTab == AppTab.ADMIN_PANEL,
                            isDarkMode = isDarkMode,
                            onClick = { viewModel.setTab(AppTab.ADMIN_PANEL) },
                            tag = "nav_admin_customization",
                            badgeCount = analytics.onlineUsersNow
                        )
                    } else {
                        BottomNavItem(
                            title = if (isUrdu) "ملک آئی سی" else "Malik IC",
                            icon = Icons.Default.Storefront,
                            isSelected = currentTab == AppTab.MALIK_IC,
                            isDarkMode = isDarkMode,
                            onClick = { viewModel.setTab(AppTab.MALIK_IC) },
                            tag = "nav_malik_ic"
                        )
                    }
                    }
                }
            }
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            val saveableStateHolder = rememberSaveableStateHolder()
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isExpandedWidth && !hideNavForPosFocus) {
                    NavigationRail(
                        containerColor = if (isDarkMode) Color(0xFF0F172A) else Color.White,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        NavigationRailItem(
                            selected = currentTab == AppTab.RATES,
                            onClick = { viewModel.setTab(AppTab.RATES) },
                            icon = { Icon(Icons.Default.CurrencyExchange, contentDescription = "Rates") },
                            label = { Text(if (isUrdu) "ریٹس" else "Rates", fontSize = 10.sp) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldPrimary.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier.testTag("nav_rates")
                        )
                        NavigationRailItem(
                            selected = currentTab == AppTab.TRENDS,
                            onClick = { viewModel.setTab(AppTab.TRENDS) },
                            icon = { Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = "30D Trends") },
                            label = { Text(if (isUrdu) "ٹرینڈز" else "Trends", fontSize = 10.sp) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldPrimary.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier.testTag("nav_trends")
                        )
                        NavigationRailItem(
                            selected = currentTab == AppTab.CALCULATOR,
                            onClick = { viewModel.setTab(AppTab.CALCULATOR) },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (lotItems.isNotEmpty()) {
                                            Badge(containerColor = Color(0xFFEF4444), contentColor = Color.White) {
                                                Text(lotItems.size.toString(), fontSize = 9.sp)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Calculate, contentDescription = "Lot Calculator")
                                }
                            },
                            label = { Text(if (isUrdu) "لاٹ حساب" else "Lot Calc", fontSize = 10.sp) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldPrimary.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier.testTag("nav_calculator_fab")
                        )
                        NavigationRailItem(
                            selected = currentTab == AppTab.IC_CHECKER,
                            onClick = { viewModel.setTab(AppTab.IC_CHECKER) },
                            icon = { Icon(Icons.Default.Memory, contentDescription = "IC Decoder") },
                            label = { Text(if (isUrdu) "آئی سی چیکر" else "IC Decoder", fontSize = 10.sp) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldPrimary.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier.testTag("nav_ic_checker")
                        )
                        if (isAdminMode) {
                            val railAnalytics by viewModel.customerAnalytics.collectAsStateWithLifecycle()
                            NavigationRailItem(
                                selected = currentTab == AppTab.ADMIN_PANEL,
                                onClick = { viewModel.setTab(AppTab.ADMIN_PANEL) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (railAnalytics.onlineUsersNow > 0) {
                                                Badge(
                                                    containerColor = EmeraldPrimary,
                                                    contentColor = Color.White
                                                ) {
                                                    Text(
                                                        text = railAnalytics.onlineUsersNow.toString(),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin")
                                    }
                                },
                                label = { Text(if (isUrdu) "ایڈمن" else "Admin", fontSize = 10.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = EmeraldPrimary,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldPrimary.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag("nav_admin_customization")
                            )
                        } else {
                            NavigationRailItem(
                                selected = currentTab == AppTab.MALIK_IC,
                                onClick = { viewModel.setTab(AppTab.MALIK_IC) },
                                icon = { Icon(Icons.Default.Storefront, contentDescription = "Malik IC") },
                                label = { Text(if (isUrdu) "ملک آئی سی" else "Malik IC", fontSize = 10.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = EmeraldPrimary,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldPrimary.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag("nav_malik_ic")
                            )
                        }
                    }
                }
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        (fadeIn(tween(160, easing = EaseOut)) +
                            scaleIn(initialScale = 0.985f, animationSpec = tween(160, easing = EaseOut)))
                            .togetherWith(fadeOut(tween(120, easing = EaseOut)))
                    },
                    label = "main_tab_transition",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) { targetTab ->
            saveableStateHolder.SaveableStateProvider(key = targetTab) {
                when (targetTab) {
                    AppTab.RATES -> RatesScreen(
                        viewModel = viewModel,
                        onNavigateToCalculator = { viewModel.setTab(AppTab.CALCULATOR) }
                    )
                    AppTab.FIRESTORE_RATES -> FirestoreDailyScrapRatesScreen(
                        viewModel = viewModel,
                        onNavigateToCalculator = { viewModel.setTab(AppTab.CALCULATOR) }
                    )
                    AppTab.TRENDS -> TrendsScreen(
                        viewModel = viewModel,
                        initialCategory = trendSelectedCategory
                    )
                    AppTab.IC_CHECKER -> IcCheckerScreen(
                        viewModel = viewModel,
                        onNavigateToCalculator = { viewModel.setTab(AppTab.CALCULATOR) }
                    )
                    AppTab.CALCULATOR -> CalculatorScreen(
                        viewModel = viewModel,
                        onNavigateToRates = { viewModel.setTab(AppTab.RATES) }
                    )
                    AppTab.MALIK_IC -> MalikIcScreen(
                        viewModel = viewModel
                    )
                    AppTab.GUIDE -> GuideScreen()
                    AppTab.ADMIN_PANEL -> {
                        if (isAdminMode) {
                            AdminCustomizationScreen(viewModel = viewModel)
                        } else {
                            RatesScreen(
                                viewModel = viewModel,
                                onNavigateToCalculator = { viewModel.setTab(AppTab.CALCULATOR) }
                            )
                        }
                    }
                }
            }
        }
            }
        }

        // Toggleable Draggable Quick-Access Bubble
        if (isInAppFloatingBubbleEnabled && !hideNavForPosFocus) {
            val density = LocalDensity.current
            val bubbleSizePx = with(density) { 52.dp.toPx() }
            val minDragX = with(density) { -(maxWidth - 76.dp).coerceAtLeast(0.dp).toPx() }
            val minDragY = with(density) { -(maxHeight - 200.dp).coerceAtLeast(0.dp).toPx() }
            var dragOffsetX by remember { mutableFloatStateOf(0f) }
            var dragOffsetY by remember { mutableFloatStateOf(0f) }
            var isBubbleMenuExpanded by remember { mutableStateOf(false) }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 14.dp, bottom = 84.dp)
                    .offset { IntOffset(dragOffsetX.roundToInt(), dragOffsetY.roundToInt()) }
            ) {
                AnimatedVisibility(
                    visible = isBubbleMenuExpanded,
                    enter = FastMotion.fastFadeScaleIn(initialScale = 0.85f),
                    exit = FastMotion.fastFadeScaleOut(targetScale = 0.85f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isDarkMode) Color(0xFF0F172A) else Color.White,
                        border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.55f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier.testTag("floating_quick_bubble_menu")
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuickBubbleActionPill(
                                icon = Icons.Default.Search,
                                label = if (isUrdu) "🔍 فوری آئی سی سرچ" else "🔍 Quick IC Popup",
                                tint = EmeraldPrimary,
                                onClick = {
                                    isBubbleMenuExpanded = false
                                    val popupIntent = Intent(context, QuickIcSearchActivity::class.java).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    }
                                    runCatching { context.startActivity(popupIntent) }.onFailure {
                                        android.widget.Toast.makeText(
                                            context,
                                            if (isUrdu) "فوری سرچ ونڈو نہیں کھل سکی" else "Could not open Quick IC Popup",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                tag = "floating_bubble_quick_ic"
                            )
                            QuickBubbleActionPill(
                                icon = Icons.Default.CameraAlt,
                                label = if (isUrdu) "📷 کیمرہ اسکین" else "📷 Camera IC Scan",
                                tint = Color(0xFF0284C7),
                                onClick = {
                                    isBubbleMenuExpanded = false
                                    viewModel.requestScannerLaunch()
                                },
                                tag = "floating_bubble_camera_scan"
                            )
                            QuickBubbleActionPill(
                                icon = Icons.Default.AddToHomeScreen,
                                label = if (isUrdu) "📌 ہوم ویجٹ شامل کریں" else "📌 Add Home Widget",
                                tint = GoldAccent,
                                onClick = {
                                    isBubbleMenuExpanded = false
                                    val pinned = com.example.widget.QuickIcWidgetProvider.pinQuickWidget(context)
                                    if (!pinned) {
                                        Toast.makeText(
                                            context,
                                            if (isUrdu) "ہوم اسکرین پر خالی جگہ دبا کر 'Malik Mobile IC' ویجٹ شامل کریں۔"
                                            else "Long-press Home Screen -> Widgets -> add 'Malik Mobile IC'.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                },
                                tag = "floating_bubble_pin_widget"
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .pointerInput(minDragX, minDragY, bubbleSizePx) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                dragOffsetX = (dragOffsetX + dragAmount.x).coerceIn(minDragX, 0f)
                                dragOffsetY = (dragOffsetY + dragAmount.y).coerceIn(minDragY, 24f)
                            }
                        }
                        .shadow(elevation = 10.dp, shape = CircleShape, spotColor = EmeraldPrimary)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF10B981), Color(0xFF047857))
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                        .clickable { isBubbleMenuExpanded = !isBubbleMenuExpanded }
                        .testTag("floating_quick_bubble")
                ) {
                    Icon(
                        imageVector = if (isBubbleMenuExpanded) Icons.Default.Close else Icons.Default.Memory,
                        contentDescription = if (isUrdu) "فوری ببل" else "Quick IC Bubble",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickBubbleActionPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    isDarkMode: Boolean = false,
    onClick: () -> Unit,
    tag: String,
    badgeCount: Int = 0
) {
    val unselectedColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val selectedColor = if (isDarkMode) Color(0xFF34D399) else EmeraldPrimary
    val animatedTint by animateColorAsState(
        targetValue = if (isSelected) selectedColor else unselectedColor,
        animationSpec = FastMotion.easeOutEnter(),
        label = "nav_item_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.12f else 1.0f,
        animationSpec = FastMotion.microBounceSpring(),
        label = "nav_item_scale"
    )
    val pillProgress by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0f,
        animationSpec = FastMotion.fastSpring(),
        label = "nav_pill_progress"
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .padding(bottom = 2.dp)
                .width(22.dp)
                .height(3.dp)
                .graphicsLayer {
                    scaleX = pillProgress
                    alpha = pillProgress
                }
                .clip(CircleShape)
                .background(selectedColor)
        )
        BadgedBox(
            badge = {
                if (badgeCount > 0) {
                    Badge(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ) {
                        Text(
                            text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = animatedTint,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }
        Text(
            text = title,
            fontSize = 9.5.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = animatedTint,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
