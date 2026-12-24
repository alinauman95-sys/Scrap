package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.model.AppLanguage
import com.example.data.model.MandiCity
import com.example.data.model.PreferredDealer
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.RateAlertNotifier
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    viewModel: ScrapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isUrdu by viewModel.isUrdu.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val appLanguage by viewModel.appLanguage.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val showUrduSubtitles by viewModel.showUrduSubtitles.collectAsState()
    val showPriceSpread by viewModel.showPriceSpread.collectAsState()
    val compactNumbers by viewModel.compactNumbers.collectAsState()
    val hideIcSearchRates by viewModel.hideIcSearchRates.collectAsState()
    val simpleCustomerMode by viewModel.simpleCustomerMode.collectAsState()
    val preferredDealer by viewModel.preferredDealer.collectAsState()
    val hapticFeedbackEnabled by viewModel.hapticFeedbackEnabled.collectAsState()
    val priceAlertsEnabled by viewModel.priceAlertsEnabled.collectAsState()
    val textScaleFactor by viewModel.textScaleFactor.collectAsState()
    val displayScaleFactor by viewModel.displayScaleFactor.collectAsState()
    val openInPosByDefault by viewModel.openInPosByDefault.collectAsState()
    val isQuickBubbleNotifEnabled by viewModel.isQuickBubbleNotifEnabled.collectAsState()
    val isInAppFloatingBubbleEnabled by viewModel.isInAppFloatingBubbleEnabled.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val remoteReleaseConfig by viewModel.remoteReleaseConfig.collectAsState()
    val hasRemoteUpdate = remoteReleaseConfig.isUpdateAvailable()
    val dealerName by viewModel.dealerName.collectAsState()
    val dealerOwner1 by viewModel.dealerOwner1.collectAsState()
    val dealerPhone1 by viewModel.dealerPhone1.collectAsState()
    val dealerOwner2 by viewModel.dealerOwner2.collectAsState()
    val dealerPhone2 by viewModel.dealerPhone2.collectAsState()
    val dealerOwner3 by viewModel.dealerOwner3.collectAsState()
    val dealerPhone3 by viewModel.dealerPhone3.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }
    var currentUser by remember { mutableStateOf(runCatching { Firebase.auth.currentUser }.getOrNull()) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        runCatching { Firebase.auth.addAuthStateListener(listener) }
        onDispose {
            runCatching { Firebase.auth.removeAuthStateListener(listener) }
        }
    }

    var customerName by remember { mutableStateOf(viewModel.getRegisteredCustomerName(context)) }
    var customerPhone by remember { mutableStateOf(viewModel.getRegisteredCustomerPhone(context)) }
    var isSavedSuccess by remember { mutableStateOf(false) }
    var isCustomerConnecting by remember { mutableStateOf(false) }
    var customerConnectError by remember { mutableStateOf<String?>(null) }
    var showShareAppDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setPriceAlertsEnabled(granted, context)
        if (granted) {
            RateAlertNotifier.sendTestAlert(context, isUrdu)
            Toast.makeText(
                context,
                if (isUrdu) "ریٹ الرٹس آن ہو گئے!" else "Live Rate Alerts enabled!",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                if (isUrdu) "نوٹیفکیشن اجازت درکار ہے" else "Notification permission required for live alerts",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val quickBubblePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.setQuickBubbleNotifEnabled(granted, context)
        if (granted) {
            Toast.makeText(
                context,
                if (isUrdu) "فوری سرچ ببل آن ہو گیا!" else "Quick Search Bubble enabled!",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                if (isUrdu) "نوٹیفکیشن اجازت درکار ہے" else "Notification permission required for Quick Bubble",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val sheetBg = if (isDarkMode) Color(0xFF0F172A) else Color.White
    val titleTextColor = if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val subtitleTextColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
    val dividerColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF1F5F9)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { viewModel.closeSettings() },
        sheetState = sheetState,
        containerColor = sheetBg,
        tonalElevation = 8.dp,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier.testTag("settings_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = AppStrings.settingsTitle(isUrdu),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp
                            ),
                            color = titleTextColor
                        )
                        Text(
                            text = AppStrings.settingsSubtitle(isUrdu),
                            style = MaterialTheme.typography.bodySmall,
                            color = subtitleTextColor,
                            fontSize = 11.5.sp
                        )
                    }
                }

                IconButton(
                    onClick = { viewModel.closeSettings() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = subtitleTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 0. ADMIN GOOGLE ACCOUNT & SIGN-OUT (Hidden for customers)
            // ========================================================
            if (isAdminMode || currentUser != null) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF0FDF4)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isDarkMode) Color(0xFF334155) else Color(0xFFBBF7D0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = "Admin Google Account",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = currentUser?.displayName?.takeIf { it.isNotBlank() }
                                        ?: if (isAdminMode) {
                                            if (isUrdu) "ایڈمن گوگل اکاؤنٹ" else "Admin Google Account"
                                        } else {
                                            if (isUrdu) "کنیکٹڈ کسٹمر (لائیو سنک)" else "Connected Customer (Live Sync)"
                                        },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = titleTextColor
                                )
                                Text(
                                    text = currentUser?.email ?: "",
                                    fontSize = 11.sp,
                                    color = subtitleTextColor
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.closeSettings()
                                if (isAdminMode) {
                                    viewModel.lockAdminMode(context, credentialManager, coroutineScope)
                                } else {
                                    viewModel.signOutCustomer(context, credentialManager)
                                }
                                Toast.makeText(
                                    context,
                                    if (isAdminMode) {
                                        if (isUrdu) "ایڈمن اکاؤنٹ سائن آؤٹ ہو گیا" else "Admin signed out"
                                    } else {
                                        if (isUrdu) "کسٹمر گوگل اکاؤنٹ سائن آؤٹ ہو گیا" else "Signed out"
                                    },
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            modifier = Modifier.testTag("settings_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Sign Out",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isUrdu) "سائن آؤٹ" else "Sign Out",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (isAdminMode) {
                        Button(
                            onClick = {
                                viewModel.closeSettings()
                                viewModel.navigateToAdminPanel()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .heightIn(min = 48.dp)
                                .testTag("settings_open_admin_center_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) {
                                    "ایڈمن سیٹنگز و 6 آف لائن ٹولز کھولیں"
                                } else {
                                    "Open Admin Control Center & 6 Offline Tools"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = dividerColor, thickness = 1.dp)
                Spacer(modifier = Modifier.height(14.dp))
            }

            // ========================================================
            // 1. DAY & NIGHT THEME MODE (دن اور رات کا موڈ)
            // ========================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = if (isDarkMode) Color(0xFF38BDF8) else Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = AppStrings.sectionTheme(isUrdu),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleTextColor
                    )
                }

                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { viewModel.setDarkMode(it, context) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF0284C7),
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFF59E0B)
                    ),
                    modifier = Modifier.testTag("settings_theme_quick_switch")
                )
            }
            Text(
                text = AppStrings.themeDesc(isUrdu),
                fontSize = 11.sp,
                color = subtitleTextColor,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            // Dedicated Day & Night Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Day Mode Button (Light)
                ThemeModeCard(
                    title = AppStrings.modeDay(isUrdu),
                    subtitle = AppStrings.modeDayDesc(isUrdu),
                    icon = Icons.Default.WbSunny,
                    accentColor = Color(0xFFF59E0B),
                    isSelected = !isDarkMode,
                    isDarkMode = isDarkMode,
                    onClick = {
                        viewModel.setDarkMode(false, context)
                        Toast.makeText(
                            context,
                            if (isUrdu) "ڈے موڈ (لائٹ تھیم) فعال کر دیا گیا ہے" else "Day Mode (Light Theme) activated",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.weight(1f),
                    tag = "day_night_day_button"
                )

                // Night Mode Button (Dark)
                ThemeModeCard(
                    title = AppStrings.modeNight(isUrdu),
                    subtitle = AppStrings.modeNightDesc(isUrdu),
                    icon = Icons.Default.DarkMode,
                    accentColor = Color(0xFF38BDF8),
                    isSelected = isDarkMode,
                    isDarkMode = isDarkMode,
                    onClick = {
                        viewModel.setDarkMode(true, context)
                        Toast.makeText(
                            context,
                            if (isUrdu) "نائٹ موڈ (ڈارک تھیم) فعال کر دیا گیا ہے" else "Night Mode (Dark Theme) activated",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    modifier = Modifier.weight(1f),
                    tag = "day_night_night_button"
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 1B. DISPLAY & FONT SIZE (ڈسپلے زوم اور لکھائی کا سائز)
            // ========================================================
            val isCustomizedScale = kotlin.math.abs(displayScaleFactor - 1.0f) > 0.02f ||
                kotlin.math.abs(textScaleFactor - 1.0f) > 0.02f
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.TextFields,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isUrdu) "ڈسپلے اور فونٹ سائز (Display & Font)" else "Display & Font Size",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleTextColor
                    )
                }

                if (isCustomizedScale) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldPrimary.copy(alpha = 0.14f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.resetDisplayAndTextSize(context) }
                            .testTag("settings_display_font_reset")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Display and Font Size",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUrdu) "ری سیٹ 100%" else "Reset 100%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }
                }
            }
            Text(
                text = if (isUrdu) "ڈسپلے سائز سے بٹن، آئیکن اور اسکرین زوم بدلتا ہے؛ فونٹ سائز سے صرف تحریر بڑی یا چھوٹی ہوتی ہے"
                       else "Display Size scales icons, cards & screen density; Font Size adjusts text only",
                fontSize = 11.sp,
                color = subtitleTextColor,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Display Size (Screen Zoom)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) "ڈسپلے سائز (Screen Zoom)" else "Display Size (Screen Zoom)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleTextColor
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldPrimary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${kotlin.math.round(displayScaleFactor * 100).toInt()}%",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                    .testTag("settings_display_size_value")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.decreaseDisplaySize(context) },
                            enabled = displayScaleFactor > 0.81f,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_display_size_decrease")
                        ) {
                            Text(
                                text = "−",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "کم جگہ (Compact)" else "Compact",
                                fontSize = 12.sp
                            )
                        }

                        Button(
                            onClick = { viewModel.increaseDisplaySize(context) },
                            enabled = displayScaleFactor < 1.29f,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_display_size_increase")
                        ) {
                            Text(
                                text = "+",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "بڑا ڈسپلے" else "Zoom In",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val displayPresets = listOf(
                            0.85f to (if (isUrdu) "85% کم" else "85%"),
                            1.00f to "100%",
                            1.15f to "115%",
                            1.30f to (if (isUrdu) "130% بڑا" else "130% Max")
                        )
                        displayPresets.forEach { (presetScale, label) ->
                            val isSelected = kotlin.math.abs(displayScaleFactor - presetScale) < 0.03f
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.setDisplayScaleFactor(presetScale, context) }
                                    .testTag("settings_display_preset_${kotlin.math.round(presetScale * 100).toInt()}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) EmeraldPrimary else titleTextColor
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = dividerColor, thickness = 1.dp)

                    // Font Size (Text Only)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) "فونٹ سائز (Font Size)" else "Font Size (Text Only)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleTextColor
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldPrimary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${kotlin.math.round(textScaleFactor * 100).toInt()}%",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                    .testTag("settings_text_size_value")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.decreaseTextSize(context) },
                            enabled = textScaleFactor > 0.86f,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_text_size_decrease")
                        ) {
                            Text(
                                text = "A-",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "چھوٹا" else "Smaller",
                                fontSize = 12.sp
                            )
                        }

                        Button(
                            onClick = { viewModel.increaseTextSize(context) },
                            enabled = textScaleFactor < 1.54f,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_text_size_increase")
                        ) {
                            Text(
                                text = "A+",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "بڑا کریں" else "Larger",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val presets = listOf(
                            1.0f to (if (isUrdu) "100%" else "100%"),
                            1.20f to (if (isUrdu) "بڑا 120%" else "120%"),
                            1.35f to (if (isUrdu) "135%" else "135%"),
                            1.55f to (if (isUrdu) "زیادہ 155%" else "155% Max")
                        )
                        presets.forEach { (presetScale, label) ->
                            val isSelected = kotlin.math.abs(textScaleFactor - presetScale) < 0.04f
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.setTextScaleFactor(presetScale, context) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) EmeraldPrimary else titleTextColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 2. LANGUAGE SETTINGS (اردو / ENGLISH)
            // ========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = AppStrings.sectionLanguage(isUrdu),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
            }
            Text(
                text = AppStrings.languageDesc(isUrdu),
                fontSize = 11.sp,
                color = subtitleTextColor,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Urdu Option Card
                LanguageChoiceCard(
                    title = "اردو (Urdu)",
                    subtitle = "مکمل اردو انٹرفیس",
                    flag = "🇵🇰",
                    isSelected = isUrdu,
                    isDarkMode = isDarkMode,
                    onClick = {
                        viewModel.setAppLanguage(AppLanguage.URDU, context)
                        Toast.makeText(context, "زبان اردو میں تبدیل کر دی گئی ہے", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    tag = "lang_choice_urdu"
                )

                // English Option Card
                LanguageChoiceCard(
                    title = "English",
                    subtitle = "Default English UI",
                    flag = "🌐",
                    isSelected = !isUrdu,
                    isDarkMode = isDarkMode,
                    onClick = {
                        viewModel.setAppLanguage(AppLanguage.ENGLISH, context)
                        Toast.makeText(context, "Language changed to English", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    tag = "lang_choice_english"
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 2. DEFAULT MANDI CITY (مرکزی منڈی کا انتخاب)
            // ========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationCity,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = AppStrings.sectionMandi(isUrdu),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
            }
            Text(
                text = AppStrings.mandiDesc(isUrdu),
                fontSize = 11.sp,
                color = subtitleTextColor,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            // Horizontal Scroll of Mandi Cities
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MandiCity.values().forEach { city ->
                    val isCitySelected = selectedCity == city
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCitySelected) EmeraldPrimary else (if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF8FAFC)),
                        border = BorderStroke(
                            1.dp,
                            if (isCitySelected) EmeraldPrimary else (if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0))
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.setDefaultCity(city, context)
                                Toast.makeText(
                                    context,
                                    if (isUrdu) "${city.cityName} منڈی منتخب ہوئی" else "Selected ${city.cityName} Mandi",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .testTag("settings_city_${city.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = city.cityName,
                                fontSize = 12.sp,
                                fontWeight = if (isCitySelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCitySelected) Color.White else titleTextColor
                            )
                            Text(
                                text = when (city) {
                                    MandiCity.PAKPATTAN -> "پاکپتن منڈی"
                                    MandiCity.LAHORE -> "ہال روڈ لاہور"
                                    MandiCity.KARACHI -> "صدر کراچی"
                                    MandiCity.GUJRANWALA -> "گوندلانوالہ"
                                    MandiCity.RAWALPINDI -> "راجہ بازار"
                                    MandiCity.FAISALABAD -> "کچہری بازار"
                                    MandiCity.MULTAN -> "گول گشت ملتان"
                                    MandiCity.PESHAWAR -> "کارخانو پشاور"
                                },
                                fontSize = 9.sp,
                                color = if (isCitySelected) Color.White.copy(alpha = 0.85f) else subtitleTextColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 3. RATE & DISPLAY FORMATTING
            // ========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = AppStrings.sectionDisplay(isUrdu),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Switch 0: Simple View (Easy AP Scrap Style Layout)
            if (!isAdminMode) {
                SettingsSwitchRow(
                    title = if (isUrdu) "سادہ ویو (آسان موڈ)" else "Simple View (Easy Mode)",
                    subtitle = if (isUrdu) "صاف اور آسان اسکرین، کم بٹنوں کے ساتھ" else "Clean easy-to-use layout with fewer options",
                    checked = simpleCustomerMode,
                    isDarkMode = isDarkMode,
                    onCheckedChange = { viewModel.setSimpleCustomerMode(it, context) },
                    tag = "settings_switch_simple_mode"
                )
            }

            // Switch 1: Dual Urdu/English Subtitles
            SettingsSwitchRow(
                title = AppStrings.dualNames(isUrdu),
                subtitle = if (isUrdu) "ہر پرزے پر انگریزی و اردو نام" else "Show both English & Urdu names on parts",
                checked = showUrduSubtitles,
                isDarkMode = isDarkMode,
                onCheckedChange = { viewModel.setShowUrduSubtitles(it, context) },
                tag = "settings_switch_urdu_subtitles"
            )

            // Switch 2: Daily High-Low Price Spread
            SettingsSwitchRow(
                title = AppStrings.priceSpread(isUrdu),
                subtitle = if (isUrdu) "مارکیٹ کا کم اور زیادہ ریٹ" else "Show high/low fluctuation band for each part",
                checked = showPriceSpread,
                isDarkMode = isDarkMode,
                onCheckedChange = { viewModel.setShowPriceSpread(it, context) },
                tag = "settings_switch_price_spread"
            )

            // Switch 3: Compact Numbers
            SettingsSwitchRow(
                title = AppStrings.compactNumbers(isUrdu),
                subtitle = if (isUrdu) "مختصر ریٹ فارمیٹ" else "Format large values (e.g. 18.5k)",
                checked = compactNumbers,
                isDarkMode = isDarkMode,
                onCheckedChange = { viewModel.setCompactNumbers(it, context) },
                tag = "settings_switch_compact_numbers"
            )

            // Switch 3b: Hide Rates in IC Search (local for admin/customer; reflects Admin global lock for customers)
            val isCustomerRatesLockedByAdmin = !isAdminMode && remoteReleaseConfig.hideIcSearchRatesForCustomers
            SettingsSwitchRow(
                title = if (isUrdu) "آئی سی سرچ میں ریٹس چھپائیں" else "Hide Rates in IC Search",
                subtitle = when {
                    isCustomerRatesLockedByAdmin && isUrdu -> "ایڈمن کی طرف سے تمام کسٹمرز کیلئے عارضی طور پر بند ہے"
                    isCustomerRatesLockedByAdmin -> "Currently hidden by Admin for all customers"
                    isUrdu -> "آئی سی سرچ، کارڈز اور کوئیک پاپ اپ میں ریٹ چھپائیں"
                    else -> "Hide PKR rates in IC Search, detail cards & quick popup"
                },
                checked = if (isCustomerRatesLockedByAdmin) true else hideIcSearchRates,
                enabled = !isCustomerRatesLockedByAdmin,
                isDarkMode = isDarkMode,
                onCheckedChange = { viewModel.setHideIcSearchRates(it, context) },
                tag = "settings_switch_hide_ic_search_rates"
            )

            // Switch 3c (Admin only): Live cloud control for ALL customers
            if (isAdminMode) {
                SettingsSwitchRow(
                    title = if (isUrdu) "تمام کسٹمرز کیلئے آئی سی ریٹس چھپائیں (لائیو)" else "Hide IC Rates for All Customers (Live)",
                    subtitle = if (isUrdu) "آن کرنے پر سبھی کسٹمرز کی ایپ میں آئی سی سرچ ریٹس فوراً چھپ جائیں گے" else "Remotely hides or shows IC Search PKR rates on every customer phone",
                    checked = remoteReleaseConfig.hideIcSearchRatesForCustomers,
                    isDarkMode = isDarkMode,
                    onCheckedChange = { hide ->
                        viewModel.setHideIcSearchRatesForAllCustomers(context, hide) { _, msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    tag = "settings_switch_admin_hide_customer_ic_rates"
                )
            }

            // Switch 4: Open App directly on Billing POS / Lot Hisab
            SettingsSwitchRow(
                title = if (isAdminMode) {
                    if (isUrdu) "ایپ کھولتے ہی فوری بلنگ (POS) کھولیں" else "Direct Billing Screen on Launch"
                } else {
                    if (isUrdu) "ایپ کھولتے ہی سیدھا لاٹ حساب کھولیں" else "Open Lot Calculator on Launch"
                },
                subtitle = if (isAdminMode) {
                    if (isUrdu) "ایپ کھلتے ہی سیدھا بلنگ کاؤنٹر اسکرین آئے گی" else "Open POS Billing Counter first when launching app"
                } else {
                    if (isUrdu) "ایپ کھلتے ہی سیدھا لاٹ حساب اسکرین آئے گی" else "Open Lot Hisab estimator first when launching app"
                },
                checked = openInPosByDefault,
                isDarkMode = isDarkMode,
                onCheckedChange = { viewModel.setOpenInPosByDefault(it, context) },
                tag = "settings_start_in_pos_switch"
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 3B. QUICK BUBBLE & HOME SCREEN IC SEARCH WIDGET
            // ========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddToHomeScreen,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isUrdu) "فوری ببل اور ہوم اسکرین آئی سی ویجٹ" else "Quick Bubble & Home Screen Widget",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
            }
            Text(
                text = if (isUrdu) {
                    "بغیر ایپ کھولے ہوم اسکرین یا کسی بھی اسکرین سے فوراً آئی سی سرچ کریں اور ایپ کھولیں۔"
                } else {
                    "Search ICs or open Malik Mobile IC anytime from your Home Screen widget, notification bubble, or Quick Settings tile."
                },
                fontSize = 11.sp,
                color = subtitleTextColor,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val pinned = com.example.widget.QuickIcWidgetProvider.pinQuickWidget(context)
                        Toast.makeText(
                            context,
                            if (pinned) {
                                if (isUrdu) "ہوم اسکرین ویجٹ شامل کرنے کی منظوری دیں" else "Confirm on your Home Screen to add widget!"
                            } else {
                                if (isUrdu) "ہوم اسکرین پر خالی جگہ دبا کر 'Malik Mobile IC' ویجٹ لگائیں"
                                else "Long-press Home Screen -> Widgets -> add 'Malik Mobile IC'"
                            },
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_pin_widget_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddToHomeScreen,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isUrdu) "ہوم ویجٹ لگائیں" else "Add Home Widget",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        viewModel.closeSettings()
                        val popupIntent = Intent(context, com.example.ui.QuickIcSearchActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        }
                        runCatching { context.startActivity(popupIntent) }.onFailure {
                            Toast.makeText(context, "Unable to open Quick IC popup", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_open_quick_ic_popup")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isUrdu) "فوری سرچ پاپ اپ" else "Quick IC Popup",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            SettingsSwitchRow(
                title = if (isUrdu) "نوٹیفکیشن فوری ببل (ہر جگہ سے)" else "Notification Quick Bubble (Anywhere)",
                subtitle = if (isUrdu) "نوٹیفکیشن پینل سے فوراً آئی سی سرچ یا ایپ کھولیں" else "Pin quick 'Search IC' & 'Open App' buttons in notification shade",
                checked = isQuickBubbleNotifEnabled,
                isDarkMode = isDarkMode,
                onCheckedChange = { enabled ->
                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !RateAlertNotifier.hasNotificationPermission(context)
                    ) {
                        quickBubblePermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.setQuickBubbleNotifEnabled(enabled, context)
                    }
                },
                tag = "settings_quick_bubble_notif_switch"
            )

            SettingsSwitchRow(
                title = if (isUrdu) "فلوٹنگ ان-ایپ ببل" else "Floating In-App Bubble",
                subtitle = if (isUrdu) "ایپ میں کہیں بھی حرکت پذیر ببل سے فوری سرچ و اسکین" else "Draggable floating shortcut inside the app for 1-tap IC lookup",
                checked = isInAppFloatingBubbleEnabled,
                isDarkMode = isDarkMode,
                onCheckedChange = { viewModel.setInAppFloatingBubbleEnabled(it, context) },
                tag = "settings_inapp_bubble_switch"
            )

            Text(
                text = if (isUrdu) {
                    "💡 ٹپ: فون کا Quick Settings پینل نیچے کھینچ کر 'Quick IC Search' بٹن شامل کریں یا ایپ آئیکن دبا کر رکھیں۔"
                } else {
                    "💡 Tip: Pull down Quick Settings to add 'Quick IC Search' tile, or long-press app icon to drag shortcuts."
                },
                fontSize = 10.5.sp,
                color = EmeraldPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 4. PRIMARY DEALER CONTACT HOTLINE
            // ========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = AppStrings.sectionContact(isUrdu),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
            }
            Text(
                text = AppStrings.contactDesc(isUrdu),
                fontSize = 11.sp,
                color = subtitleTextColor,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PreferredDealer.values().forEach { dealer ->
                    val isDealerSelected = preferredDealer == dealer
                    val dynamicTitle = when (dealer) {
                        PreferredDealer.ALI_MALIK -> dealerOwner1
                        PreferredDealer.ALI_SHAN -> dealerOwner2
                        PreferredDealer.MALIK_RIZWAN -> dealerOwner3
                    }
                    val dynamicPhone = when (dealer) {
                        PreferredDealer.ALI_MALIK -> dealerPhone1
                        PreferredDealer.ALI_SHAN -> dealerPhone2
                        PreferredDealer.MALIK_RIZWAN -> dealerPhone3
                    }
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDealerSelected) (if (isDarkMode) Color(0xFF064E3B) else Color(0xFFF0FDF4)) else (if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF8FAFC))
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isDealerSelected) EmeraldPrimary else (if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0))
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.setPreferredDealer(dealer, context)
                                Toast.makeText(
                                    context,
                                    if (isUrdu) "$dynamicTitle کو مرکزی رابطہ بنایا گیا" else "$dynamicTitle set as default dealer",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .testTag("settings_dealer_${dealer.id.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = dynamicTitle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "• $dealerName",
                                        fontSize = 10.5.sp,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(
                                    text = "Phone: $dynamicPhone (WhatsApp)",
                                    fontSize = 11.sp,
                                    color = subtitleTextColor
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isDealerSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = EmeraldPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 5. HAPTICS & SOUND ALERTS
            // ========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = AppStrings.sectionFeedback(isUrdu),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            SettingsSwitchRow(
                title = AppStrings.hapticFeedback(isUrdu),
                subtitle = if (isUrdu) "بٹن دبانے پر وائبریشن" else "Tactile vibration feedback on button press",
                checked = hapticFeedbackEnabled,
                isDarkMode = isDarkMode,
                onCheckedChange = { viewModel.setHapticFeedbackEnabled(it, context) },
                tag = "settings_switch_haptic"
            )

            SettingsSwitchRow(
                title = AppStrings.priceAlerts(isUrdu),
                subtitle = if (isUrdu) "ریٹس کی بڑی تبدیلی پر مطلع کریں" else "Notify on notable daily market price shifts",
                checked = priceAlertsEnabled,
                isDarkMode = isDarkMode,
                onCheckedChange = { enabled ->
                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !RateAlertNotifier.hasNotificationPermission(context)
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.setPriceAlertsEnabled(enabled, context)
                    }
                },
                tag = "settings_switch_price_alerts"
            )

            if (priceAlertsEnabled) {
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !RateAlertNotifier.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            RateAlertNotifier.sendTestAlert(context, isUrdu)
                            Toast.makeText(
                                context,
                                if (isUrdu) "ٹیسٹ ریٹ الرٹ بھیج دیا گیا" else "Test rate alert notification sent",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(top = 4.dp)
                        .testTag("settings_test_rate_alert_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isUrdu) "ٹیسٹ ریٹ الرٹ چیک کریں" else "Send Test Rate Alert",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }

                var lastBgSyncAt by remember(priceAlertsEnabled) {
                    mutableStateOf(com.example.data.repository.PreferencesManager.getLastBackgroundSyncAt(context))
                }
                val bgSyncStatusText = remember(lastBgSyncAt, isUrdu) {
                    if (lastBgSyncAt > 0L) {
                        val fmt = java.text.SimpleDateFormat("dd MMM • hh:mm a", java.util.Locale.getDefault())
                        if (isUrdu) "بیک گراؤنڈ سنک فعال • آخری چیک: ${fmt.format(java.util.Date(lastBgSyncAt))}"
                        else "Background auto-check active • Last check: ${fmt.format(java.util.Date(lastBgSyncAt))}"
                    } else {
                        if (isUrdu) "بیک گراؤنڈ آٹو ریٹ چیک فعال (ایپ بند ہونے پر بھی)"
                        else "Background auto-check active (works even when app is closed)"
                    }
                }
                Text(
                    text = bgSyncStatusText,
                    fontSize = 10.5.sp,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .testTag("settings_background_sync_status")
                )

                OutlinedButton(
                    onClick = {
                        viewModel.triggerImmediateBackgroundCheck(context)
                        lastBgSyncAt = System.currentTimeMillis()
                        Toast.makeText(
                            context,
                            if (isUrdu) "بیک گراؤنڈ ریٹ و الرٹ چیک شروع ہو گیا!" else "Background rate & alert check triggered!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(top = 6.dp)
                        .testTag("settings_trigger_bg_sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isUrdu) "ابھی بیک گراؤنڈ چیک چلائیں" else "Run Background Check Now",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 6. CUSTOMER & DEALER PROFILE (اختیاری رجسٹریشن)
            // ========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isUrdu) "کسٹمر / ڈیلر رجسٹریشن (اختیاری)" else "Dealer / Customer Profile (Optional)",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
            }
            Text(
                text = if (isUrdu)
                    "اپنا نام اور موبائل نمبر درج کریں تاکہ ملک موبائل آئی سی ڈیلرز پاکپتن کے ساتھ ریٹس اور سودے میں فوری رابطہ ہو سکے"
                else
                    "Save your name & phone number so Malik Mobile IC Scrap Dealers can identify and contact you for orders and deals",
                fontSize = 11.sp,
                color = subtitleTextColor,
                modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
            )

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = if (isDarkMode) Color(0xFF1E293B) else Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                val hasOsNotifPermission = RateAlertNotifier.hasNotificationPermission(context)
                val alertsFullyActive = hasOsNotifPermission && priceAlertsEnabled
                val phoneDigitsCount = customerPhone.filter { it.isDigit() }.length
                val isPhonePotentiallyShort = customerPhone.isNotBlank() && phoneDigitsCount in 1..9

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Live Connection & Alert Readiness Strip for Customer
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (alertsFullyActive) {
                            EmeraldPrimary.copy(alpha = 0.10f)
                        } else {
                            Color(0xFFF59E0B).copy(alpha = 0.12f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (alertsFullyActive) EmeraldPrimary.copy(alpha = 0.35f)
                            else Color(0xFFF59E0B).copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldPrimary)
                                    )
                                    Text(
                                        text = if (currentUser != null) {
                                            if (isUrdu) "لائیو گوگل اکاؤنٹ سنک ✓" else "Live Google Sync Active ✓"
                                        } else {
                                            if (isUrdu) "لائیو گیسٹ ہارٹ بیٹ فعال ✓" else "Live Guest Heartbeat Active ✓"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary
                                    )
                                }
                                Text(
                                    text = "${selectedCity.cityName} • v${BuildConfig.VERSION_NAME}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = subtitleTextColor
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (alertsFullyActive) {
                                        if (isUrdu) "🔔 لائیو ریٹ الرٹس: آن ہیں" else "🔔 Live Rate Alerts: ON"
                                    } else {
                                        if (isUrdu) "🔕 ریٹ الرٹس بند ہیں — آن کریں" else "🔕 Rate Alerts paused — tap to enable"
                                    },
                                    fontSize = 10.5.sp,
                                    color = if (alertsFullyActive) EmeraldPrimary else Color(0xFFD97706),
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!alertsFullyActive) {
                                    Text(
                                        text = if (isUrdu) "آن کریں" else "Enable",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFD97706),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                if (!hasOsNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    viewModel.setPriceAlertsEnabled(true, context)
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                            .testTag("settings_customer_enable_alerts_btn")
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = customerName,
                        onValueChange = {
                            customerName = it
                            isSavedSuccess = false
                        },
                        label = { Text(if (isUrdu) "آپ کا نام یا دکان کا نام" else "Your Name / Shop Name", fontSize = 12.sp) },
                        placeholder = { Text("e.g. Haji Electronics / احمد موبائل", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_customer_name_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = customerPhone,
                        onValueChange = {
                            customerPhone = it
                            isSavedSuccess = false
                        },
                        label = { Text(if (isUrdu) "موبائل یا واٹس ایپ نمبر" else "Mobile / WhatsApp Number", fontSize = 12.sp) },
                        placeholder = { Text("e.g. 03001234567", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = isPhonePotentiallyShort,
                        supportingText = if (isPhonePotentiallyShort) {
                            {
                                Text(
                                    text = if (isUrdu) "مکمل 11 ہندسوں کا نمبر لکھیں (مثلاً 03001234567)" else "Enter complete 11-digit mobile number (e.g. 03001234567)",
                                    fontSize = 10.sp
                                )
                            }
                        } else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_customer_phone_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            viewModel.updateCustomerRegistration(context, customerName, customerPhone)
                            isSavedSuccess = true
                            Toast.makeText(
                                context,
                                if (currentUser != null) {
                                    if (isUrdu) "پروفائل اور نمبر لائیو سنک ہو گیا!" else "Profile saved & synced live!"
                                } else {
                                    if (isUrdu) "نمبر محفوظ ہو گیا اور ملک آئی سی لائیو سسٹم میں اپڈیٹ ہو گیا ✓" else "Saved & synced live with Malik IC ✓"
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_save_customer_profile_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSavedSuccess) {
                                if (isUrdu) "محفوظ شدہ (Saved)" else "Profile Saved"
                            } else {
                                if (isUrdu) "نمبر و نام محفوظ کریں" else "Save Contact Info"
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // 1-Tap Direct WhatsApp Dealer Card Registration
                    OutlinedButton(
                        onClick = {
                            viewModel.updateCustomerRegistration(context, customerName, customerPhone)
                            isSavedSuccess = true
                            viewModel.shareCustomerSelfRegistrationWhatsApp(context, customerName, customerPhone)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF16A34A)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_customer_whatsapp_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Chat,
                            contentDescription = "Send Registration on WhatsApp",
                            tint = Color(0xFF16A34A),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUrdu) "میری تفصیل واٹس ایپ پر بھیجیں" else "Send My Info on WhatsApp",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    }

                    // 1-Tap Optional Google Connect for Live Customer Registration
                    if (currentUser != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldPrimary.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = "Synced",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isUrdu) "لائیو کسٹمر لسٹ سے کنیکٹڈ ✓" else "Connected to Live Customer List ✓",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary
                                    )
                                    Text(
                                        text = currentUser?.email ?: "Google Synced",
                                        fontSize = 10.sp,
                                        color = subtitleTextColor
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                customerConnectError = null
                                val activeCredentialManager = credentialManager
                                if (activeCredentialManager == null) {
                                    customerConnectError = if (isUrdu) {
                                        "اس ڈیوائس پر گوگل سائن اِن دستیاب نہیں"
                                    } else {
                                        "Google Sign-In is unavailable on this device."
                                    }
                                    return@OutlinedButton
                                }
                                isCustomerConnecting = true
                                viewModel.updateCustomerRegistration(context, customerName, customerPhone)
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = activeCredentialManager,
                                    scope = coroutineScope,
                                    onAuthSuccess = {
                                        isCustomerConnecting = false
                                        viewModel.updateCustomerRegistration(context, customerName, customerPhone)
                                        viewModel.recordAppLaunch(context, force = true)
                                        isSavedSuccess = true
                                        Toast.makeText(
                                            context,
                                            if (isUrdu) "مبارک! آپ ملک آئی سی لائیو لسٹ میں رجسٹر ہو گئے" else "Connected! You are now registered live with Malik IC",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    },
                                    onAuthError = { msg ->
                                        isCustomerConnecting = false
                                        customerConnectError = msg
                                    },
                                    onAuthCancelled = {
                                        isCustomerConnecting = false
                                    }
                                )
                            },
                            enabled = !isCustomerConnecting,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_customer_google_connect_btn")
                        ) {
                            if (isCustomerConnecting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = EmeraldPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isUrdu) "کنیکٹ ہو رہا ہے..." else "Connecting...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUrdu) "1-Tap گوگل سے لائیو رجسٹر کریں" else "1-Tap Google Register (Live Sync)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                            }
                        }

                        if (!customerConnectError.isNullOrBlank()) {
                            Text(
                                text = customerConnectError ?: "",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 7. CLOUD SYNC & DATA CONTROLS
            // ========================================================
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = AppStrings.sectionCloud(isUrdu),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = titleTextColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.triggerManualSync(context)
                        viewModel.refreshFirestoreDailyRates(context)
                        Toast.makeText(
                            context,
                            if (isUrdu) "کلاؤڈ ریٹس سنک ہو رہے ہیں..." else "Syncing Firestore cloud rates...",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)
                    ),
                    border = BorderStroke(1.dp, if (isDarkMode) Color(0xFF334155) else Color(0xFFCBD5E1)),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_sync_cloud_button")
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isUrdu) "کلاؤڈ سنک" else "Sync Cloud",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isAdminMode) {
                    OutlinedButton(
                        onClick = {
                            viewModel.resetRatesToDefault(context)
                            Toast.makeText(
                                context,
                                if (isUrdu) "ریٹس فیکٹری ڈیفالٹس پر بحال ہو گئے" else "Rates restored to defaults",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("settings_reset_defaults_button")
                    ) {
                        Text(
                            text = if (isUrdu) "ڈیفالٹ ریٹس" else "Reset Rates",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 8. APP USER GUIDE & GOLD RECOVERY SCRAP MANUAL (PDF)
            // ========================================================
            OutlinedButton(
                onClick = {
                    viewModel.closeSettings()
                    viewModel.setTab(AppTab.GUIDE)
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (isDarkMode) Color(0xFF38BDF8) else Color(0xFF0284C7)
                ),
                border = BorderStroke(1.dp, if (isDarkMode) Color(0xFF0284C7) else Color(0xFFBAE6FD)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_open_guide_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUrdu) "📖 مکمل ایپ گائیڈ و سونا ریکوری طریقہ کار (PDF)" else "📖 Full App Guide & Gold Scrap Manual (PDF)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = { showShareAppDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_share_app_qr_button")
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode2,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUrdu) "📲 دوستوں کو ایپ شیئر کریں (QR و واٹس ایپ لنک)" else "📲 Share App & QR Invite (Grow Reach)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // ========================================================
            // 9. ADMIN CONTROL PANEL SHORTCUT (Visible only when Admin is signed in)
            // ========================================================
            if (isAdminMode) {
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        viewModel.closeSettings()
                        viewModel.navigateToAdminPanel()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_open_admin_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isUrdu) "مکمل ایڈمن کنٹرول سنٹر کھولیں" else "Open Full Admin Control Center",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(14.dp))

            // ========================================================
            // 10. APP VERSION & BUILD INFO
            // ========================================================
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isDarkMode) Color(0xFF16202C) else Color(0xFFF8FAFC)
                ),
                border = BorderStroke(
                    1.dp,
                    if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        viewModel.closeSettings()
                        viewModel.openChangelogDialog()
                    }
                    .testTag("settings_app_version_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VerifiedUser,
                                    contentDescription = if (isUrdu) "ایپ ورژن" else "App Version",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isUrdu) "ایپ ورژن (App Version)" else "App Version",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = titleTextColor
                                )
                                Text(
                                    text = if (isUrdu) {
                                        "ورژن ${BuildConfig.VERSION_NAME} • بلڈ نمبر ${BuildConfig.VERSION_CODE}"
                                    } else {
                                        "Version ${BuildConfig.VERSION_NAME} • Build ${BuildConfig.VERSION_CODE}"
                                    },
                                    fontSize = 11.sp,
                                    color = subtitleTextColor
                                )
                            }
                        }

                        var versionTapCount by remember { mutableIntStateOf(0) }
                        var lastVersionTapMs by remember { mutableLongStateOf(0L) }
                        Surface(
                            color = if (hasRemoteUpdate) Color(0xFFF59E0B).copy(alpha = 0.16f) else EmeraldPrimary.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (hasRemoteUpdate) Color(0xFFF59E0B) else EmeraldPrimary.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    if (!isAdminMode) {
                                        val now = System.currentTimeMillis()
                                        versionTapCount = if (now - lastVersionTapMs < 1500L) versionTapCount + 1 else 1
                                        lastVersionTapMs = now
                                        if (versionTapCount >= 5) {
                                            versionTapCount = 0
                                            viewModel.closeSettings()
                                            viewModel.requestAdminAccess()
                                        }
                                    }
                                }
                                .testTag("settings_app_version_badge")
                        ) {
                            Text(
                                text = if (hasRemoteUpdate) {
                                    if (isUrdu) "اپڈیٹ v${remoteReleaseConfig.latestVersionName}" else "v${remoteReleaseConfig.latestVersionName} Ready"
                                } else {
                                    "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasRemoteUpdate) Color(0xFFD97706) else EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (hasRemoteUpdate) {
                        Button(
                            onClick = {
                                viewModel.closeSettings()
                                viewModel.openRemoteUpdateDialog()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_remote_update_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) {
                                    "🚀 نیا ورژن v${remoteReleaseConfig.latestVersionName} ابھی اپڈیٹ کریں"
                                } else {
                                    "🚀 Update Now to v${remoteReleaseConfig.latestVersionName} (Build ${remoteReleaseConfig.latestVersionCode})"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.closeSettings()
                            viewModel.openChangelogDialog()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_whats_new_button")
                    ) {
                        Text(
                            text = if (isUrdu) "✨ نئی اپڈیٹس اور تبدیلیوں کی تفصیل (What's New)" else "✨ View What's New & Upgrade Notes",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, subtitleTextColor.copy(alpha = 0.35f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = titleTextColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_privacy_policy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUrdu) "🔒 پرائیویسی پالیسی اور ڈیٹا سیفٹی" else "🔒 Privacy Policy & Store Data Safety",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Footer note
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Malik Mobile IC Scrap Dealers • Pakpattan Mandi • v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }

    if (showShareAppDialog) {
        ShareAppInviteDialog(
            viewModel = viewModel,
            onDismiss = { showShareAppDialog = false }
        )
    }

    if (showPrivacyDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = {
                Text(
                    text = if (isUrdu) "🔒 پرائیویسی پالیسی — ملک موبائل آئی سی" else "🔒 Privacy Policy & Data Safety",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isUrdu) {
                            "• کوئی اشتہارات (Ads) نہیں اور نہ ہی آپ کا ڈیٹا فروخت کیا جاتا ہے۔\n" +
                                "• کیمرہ صرف آئی سی کوڈ اسکین کرنے کے لیے، اور تصاویر کے لیے بغیر پرمیشن Android Photo Picker استعمال ہوتا ہے۔\n" +
                                "• اختیاری نام/نمبر اور ریٹ الرٹس صرف آپ کی سہولت اور واٹس ایپ کوٹس کے لیے محفوظ ہوتے ہیں۔\n" +
                                "• رابطہ / ڈیٹا حذف درخواست: aminashan052@gmail.com (عید گاہ روڈ پاکپتن)"
                        } else {
                            "• Zero third-party ads or data selling.\n" +
                                "• Camera is used strictly for on-device IC scanning; photos use Android's zero-permission Photo Picker.\n" +
                                "• Optional name, phone, saved quotes, and rate alerts are stored securely for your wholesale inquiries.\n" +
                                "• Contact / Deletion Requests: aminashan052@gmail.com (Eid Gah Road, Pakpattan)"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("close_privacy_policy_dialog")
                ) {
                    Text(if (isUrdu) "سمجھ گیا" else "OK")
                }
            }
        )
    }
}

@Composable
private fun ThemeModeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    isDarkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected && isDarkMode -> Color(0xFF1E293B)
                isSelected && !isDarkMode -> Color(0xFFF0FDF4)
                isDarkMode -> Color(0xFF16202C)
                else -> Color(0xFFF8FAFC)
            }
        ),
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) accentColor else (if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0))
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (isSelected) 0.22f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Active",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) accentColor else (if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A))
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
        }
    }
}

@Composable
private fun LanguageChoiceCard(
    title: String,
    subtitle: String,
    flag: String,
    isSelected: Boolean,
    isDarkMode: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected && isDarkMode -> Color(0xFF064E3B)
                isSelected && !isDarkMode -> Color(0xFFF0FDF4)
                isDarkMode -> Color(0xFF16202C)
                else -> Color(0xFFF8FAFC)
            }
        ),
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) EmeraldPrimary else (if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0))
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = flag, fontSize = 20.sp)
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(EmeraldPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Active",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) EmeraldPrimary else (if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A))
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    isDarkMode: Boolean = false,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isDarkMode) Color(0xFFF8FAFC) else Color(0xFF0F172A)
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = EmeraldPrimary,
                uncheckedThumbColor = if (isDarkMode) Color(0xFF64748B) else Color(0xFF94A3B8),
                uncheckedTrackColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
