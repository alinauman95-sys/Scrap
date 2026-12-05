package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.model.MandiCity
import com.example.data.model.ScrapCategory
import com.example.data.model.ScrapRateItem
import com.example.ui.components.AdminBulkRatesSheetSection
import com.example.ui.components.AdminDispatchBiltySection
import com.example.ui.components.AdminProfitLedgerSection
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ScrapViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

enum class AdminSection(val title: String, val urduTitle: String) {
    PROFILE("Shop Profile", "دکان و رابطہ"),
    ANALYTICS("Live Customers", "آن لائن کسٹمرز"),
    QUICK_SHEET("1-Page Rates", "تمام ریٹس 1 صفحہ"),
    RATES("Rates Catalog", "ریٹس لسٹ"),
    DISPATCH("Bilty & Dispatch", "بلٹی و پارسل"),
    PROFIT("Profit Ledger", "منافع رپورٹ"),
    BATCH("Batch Updates", "ایک ساتھ ریٹ"),
    MARGINS("City Margins", "منڈیوں کا تناسب"),
    SECURITY("Security & Reset", "سیکیورٹی و ری سیٹ"),
    SETTINGS("App Settings", "سیٹنگز و زبان")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCustomizationScreen(
    viewModel: ScrapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    var selectedSection by remember { mutableStateOf(AdminSection.PROFILE) }

    // Start listening to live customer analytics whenever Admin mode is active
    LaunchedEffect(isAdminMode) {
        viewModel.startListeningToAnalytics(context)
    }

    // Intercept back button to return to Rates board
    BackHandler {
        viewModel.setTab(AppTab.RATES)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.setTab(AppTab.RATES) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "ADMIN CONTROL CENTER",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "مکمل ایڈمن کنٹرول • ریٹس، رابطہ و پروفائل",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        viewModel.lockAdminMode(context, credentialManager, coroutineScope)
                        Toast.makeText(context, "Signed out & locked Admin mode", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lock", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Section Selector Tabs (White & Solid Black styling)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AdminSection.values().forEach { section ->
                val isSelected = selectedSection == section
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedSection = section }
                        .testTag("admin_tab_${section.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = section.title,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = section.urduTitle,
                            fontSize = 9.5.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Section Body
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when (selectedSection) {
                AdminSection.PROFILE -> AdminBusinessProfileSection(viewModel = viewModel)
                AdminSection.ANALYTICS -> AdminCustomerAnalyticsSection(viewModel = viewModel)
                AdminSection.QUICK_SHEET -> AdminBulkRatesSheetSection(viewModel = viewModel)
                AdminSection.RATES -> AdminRatesCatalogSection(
                    viewModel = viewModel,
                    onOpenBulkSheet = { selectedSection = AdminSection.QUICK_SHEET }
                )
                AdminSection.DISPATCH -> AdminDispatchBiltySection(viewModel = viewModel)
                AdminSection.PROFIT -> AdminProfitLedgerSection(viewModel = viewModel)
                AdminSection.BATCH -> AdminBatchAdjustmentSection(viewModel = viewModel)
                AdminSection.MARGINS -> AdminCityMarginsSection(viewModel = viewModel)
                AdminSection.SECURITY -> AdminSecuritySection(viewModel = viewModel)
                AdminSection.SETTINGS -> AdminSettingsSection(viewModel = viewModel)
            }
        }
    }
}

// -------------------------------------------------------------
// SECTION 1: BUSINESS PROFILE & LIVE BROADCAST CUSTOMIZATION
// -------------------------------------------------------------
@Composable
private fun AdminBusinessProfileSection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val currentShopName by viewModel.dealerName.collectAsState()
    val currentO1Name by viewModel.dealerOwner1.collectAsState()
    val currentO1Phone by viewModel.dealerPhone1.collectAsState()
    val currentO2Name by viewModel.dealerOwner2.collectAsState()
    val currentO2Phone by viewModel.dealerPhone2.collectAsState()
    val currentO3Name by viewModel.dealerOwner3.collectAsState()
    val currentO3Phone by viewModel.dealerPhone3.collectAsState()
    val currentLocation by viewModel.dealerLocation.collectAsState()
    val currentSpecialty by viewModel.dealerSpecialty.collectAsState()
    val currentAnnouncement by viewModel.announcementText.collectAsState()
    val currentAnnouncementEnabled by viewModel.isAnnouncementEnabled.collectAsState()

    var shopName by remember(currentShopName) { mutableStateOf(currentShopName) }
    var location by remember(currentLocation) { mutableStateOf(currentLocation) }
    var specialty by remember(currentSpecialty) { mutableStateOf(currentSpecialty) }

    var o1Name by remember(currentO1Name) { mutableStateOf(currentO1Name) }
    var o1Phone by remember(currentO1Phone) { mutableStateOf(currentO1Phone) }
    var o1Wa by remember(currentO1Phone) {
        mutableStateOf(
            com.example.util.InputSanitizer.normalizeWhatsAppNumber(
                currentO1Phone,
                com.example.data.repository.ScrapRepository.DEALER_WHATSAPP_1
            )
        )
    }

    var o2Name by remember(currentO2Name) { mutableStateOf(currentO2Name) }
    var o2Phone by remember(currentO2Phone) { mutableStateOf(currentO2Phone) }
    var o2Wa by remember(currentO2Phone) {
        mutableStateOf(
            com.example.util.InputSanitizer.normalizeWhatsAppNumber(
                currentO2Phone,
                com.example.data.repository.ScrapRepository.DEALER_WHATSAPP_2
            )
        )
    }

    var o3Name by remember(currentO3Name) { mutableStateOf(currentO3Name) }
    var o3Phone by remember(currentO3Phone) { mutableStateOf(currentO3Phone) }
    var o3Wa by remember(currentO3Phone) {
        mutableStateOf(
            com.example.util.InputSanitizer.normalizeWhatsAppNumber(
                currentO3Phone,
                com.example.data.repository.ScrapRepository.DEALER_WHATSAPP_3
            )
        )
    }

    var announcement by remember(currentAnnouncement) { mutableStateOf(currentAnnouncement) }
    var announcementEnabled by remember(currentAnnouncementEnabled) { mutableStateOf(currentAnnouncementEnabled) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🏢 SHOP BRAND & LOCATION",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Customize the business name, Pakpattan address, and description shown on all app headers and WhatsApp quotations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = shopName,
                        onValueChange = { shopName = it },
                        label = { Text("Shop / Business Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Physical Location / Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = specialty,
                        onValueChange = { specialty = it },
                        label = { Text("Specialty / Business Tagline") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "👥 PARTNERS & CONTACT NUMBERS",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Partner 1 (Ali Malik Desk)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = o1Name,
                            onValueChange = { o1Name = it },
                            label = { Text("Name") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = o1Phone,
                            onValueChange = { o1Phone = it },
                            label = { Text("Calling Phone") },
                            modifier = Modifier.weight(1.3f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Partner 2 (Ali Shan Desk)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = o2Name,
                            onValueChange = { o2Name = it },
                            label = { Text("Name") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = o2Phone,
                            onValueChange = { o2Phone = it },
                            label = { Text("Calling Phone") },
                            modifier = Modifier.weight(1.3f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Partner 3 (Malik Rizwan Desk)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = o3Name,
                            onValueChange = { o3Name = it },
                            label = { Text("Name") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = o3Phone,
                            onValueChange = { o3Phone = it },
                            label = { Text("Calling Phone") },
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "📢 LIVE MANDI BROADCAST ALERT",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Displays a high-visibility live notice banner at top of the Rates screen.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = announcementEnabled,
                            onCheckedChange = { announcementEnabled = it }
                        )
                    }

                    if (announcementEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val adminBulletinPresets = remember {
                            listOf(
                                "🔥 Urgent Buying" to "🔥 URGENT BUYING: 5G Boards, eMCP & UFS ICs at Extra Mandi Cash Rates Today!",
                                "🚚 Biltee Cutoff" to "🚚 All-Pakistan Biltee & Parcel Desk Open till 7 PM — Instant JazzCash / Bank Transfer!",
                                "📈 Market Strong" to "📈 Gold & Board Market Up Today — Send Your Board Lot Photos for Instant Quote!",
                                "🕌 Friday Hours" to "🕌 Jumma Timings: Pakpattan Mandi Open 9 AM–1 PM & 3 PM–9 PM."
                            )
                        }
                        Text(
                            text = "1-Tap Urgent Buying Presets:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            adminBulletinPresets.forEachIndexed { idx, (label, msg) ->
                                FilterChip(
                                    selected = announcement == msg,
                                    onClick = { announcement = msg },
                                    label = { Text(label, fontSize = 11.sp) },
                                    modifier = Modifier.testTag("admin_bulletin_preset_$idx")
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = announcement,
                            onValueChange = { announcement = it },
                            label = { Text("Alert Message (English or Urdu)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val cleanWa1 = com.example.util.InputSanitizer.normalizeWhatsAppNumber(
                        o1Phone,
                        com.example.data.repository.ScrapRepository.DEALER_WHATSAPP_1
                    )
                    val cleanWa2 = com.example.util.InputSanitizer.normalizeWhatsAppNumber(
                        o2Phone,
                        com.example.data.repository.ScrapRepository.DEALER_WHATSAPP_2
                    )
                    val cleanWa3 = com.example.util.InputSanitizer.normalizeWhatsAppNumber(
                        o3Phone,
                        com.example.data.repository.ScrapRepository.DEALER_WHATSAPP_3
                    )
                    viewModel.updateBusinessProfile(
                        context = context,
                        name = shopName,
                        o1Name = o1Name,
                        o1Phone = o1Phone,
                        o1Wa = cleanWa1,
                        o2Name = o2Name,
                        o2Phone = o2Phone,
                        o2Wa = cleanWa2,
                        location = location,
                        specialty = specialty,
                        announcement = announcement,
                        annEnabled = announcementEnabled,
                        o3Name = o3Name,
                        o3Phone = o3Phone,
                        o3Wa = cleanWa3
                    )
                    Toast.makeText(context, "Business Profile & Contact details saved!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_business_profile_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Profile & Broadcast", fontWeight = FontWeight.Bold)
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// -------------------------------------------------------------
// SECTION 2: RATES CATALOG (FULL CRUD)
// -------------------------------------------------------------
@Composable
private fun AdminRatesCatalogSection(
    viewModel: ScrapViewModel,
    onOpenBulkSheet: () -> Unit = {}
) {
    val context = LocalContext.current
    val allRates by viewModel.allRates.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(ScrapCategory.ALL) }

    var editingItem by remember { mutableStateOf<ScrapRateItem?>(null) }
    var itemToDelete by remember { mutableStateOf<ScrapRateItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredRates = remember(allRates, searchQuery, selectedCat) {
        allRates.filter { item ->
            val matchCat = selectedCat == ScrapCategory.ALL || item.category == selectedCat
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                item.name.lowercase().contains(q) ||
                item.urduName.lowercase().contains(q) ||
                item.description.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
    ) {
        // Quick shortcut banner to 1-Page All-Items Rate Sheet
        Button(
            onClick = onOpenBulkSheet,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldPrimary,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_bulk_rate_sheet_btn")
        ) {
            Icon(Icons.Default.PriceChange, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "⚡ Update All ${allRates.size} Rates on 1 Page (تمام ریٹس ایک صفحے پر)",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search & Add New Rate Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search catalog items...", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("admin_add_new_rate_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add New", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Category Filter Chips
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
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Showing ${filteredRates.size} Items (Tap item to modify price, range or delete)",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))

        // Catalog List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredRates, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.urduName,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${item.category.displayName} • ${item.purityOrGrade}",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Rs. ${"%,.0f".format(item.pricePkr)}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "/ ${item.unit}",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Controls Row: Hot Demand toggle, Edit Button, Delete Button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = item.isHotDemand,
                                    onCheckedChange = { checked ->
                                        viewModel.updateRateItemFull(
                                            context = context,
                                            id = item.id,
                                            newName = item.name,
                                            newUrdu = item.urduName,
                                            newCat = item.category,
                                            newPrice = item.pricePkr,
                                            newUnit = item.unit,
                                            newChange = item.changePkr,
                                            newLow = item.lowRangePkr,
                                            newHigh = item.highRangePkr,
                                            newGrade = item.purityOrGrade,
                                            newDesc = item.description,
                                            newHot = checked,
                                            newFeat = item.isFeatured
                                        )
                                    }
                                )
                                Text("Hot Demand", fontSize = 11.sp)
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { editingItem = item },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit", fontSize = 11.5.sp)
                                }

                                IconButton(
                                    onClick = { itemToDelete = item },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Item Dialog
    editingItem?.let { item ->
        EditRateItemDialog(
            item = item,
            onDismiss = { editingItem = null },
            onSave = { updatedItem ->
                viewModel.updateRateItemFull(
                    context = context,
                    id = updatedItem.id,
                    newName = updatedItem.name,
                    newUrdu = updatedItem.urduName,
                    newCat = updatedItem.category,
                    newPrice = updatedItem.pricePkr,
                    newUnit = updatedItem.unit,
                    newChange = updatedItem.changePkr,
                    newLow = updatedItem.lowRangePkr,
                    newHigh = updatedItem.highRangePkr,
                    newGrade = updatedItem.purityOrGrade,
                    newDesc = updatedItem.description,
                    newHot = updatedItem.isHotDemand,
                    newFeat = updatedItem.isFeatured
                )
                editingItem = null
                Toast.makeText(context, "Rate item updated successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Add Item Dialog
    if (showAddDialog) {
        AddRateItemDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { newItem ->
                viewModel.addNewScrapRateItemPersisted(context, newItem)
                showAddDialog = false
                Toast.makeText(context, "New scrap rate item added!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Delete Confirmation Dialog
    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Delete Scrap Item?") },
            text = { Text("Are you sure you want to remove '${item.name}' from the catalog?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteScrapRateItem(context, item.id)
                        itemToDelete = null
                        Toast.makeText(context, "Item deleted", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.onPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// -------------------------------------------------------------
// SECTION 3: BATCH RATE ADJUSTMENTS
// -------------------------------------------------------------
@Composable
private fun AdminBatchAdjustmentSection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val allRates by viewModel.allRates.collectAsState()

    var selectedCategory by remember { mutableStateOf(ScrapCategory.ALL) }
    var adjustmentType by remember { mutableStateOf("PERCENT") } // "PERCENT" or "FIXED"
    var adjustmentValueStr by remember { mutableStateOf("5") }
    var isIncrease by remember { mutableStateOf(true) }

    val affectedItemsCount = remember(allRates, selectedCategory) {
        if (selectedCategory == ScrapCategory.ALL) allRates.size
        else allRates.count { it.category == selectedCategory }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BATCH PRICE SURGE & CORRECTION",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = "Instantly surge or discount prices across an entire category (e.g. daily dollar fluctuation, mandi boom, or scrap lot price shifts).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Text("1. Select Target Category", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ScrapCategory.values().forEach { cat ->
                            val isSel = selectedCategory == cat
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedCategory = cat },
                                label = { Text("${cat.iconEmoji} ${cat.displayName}", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("2. Direction & Mode", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { isIncrease = true },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isIncrease) MaterialTheme.colorScheme.primary else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "▲ Price Surge (+)",
                                color = if (isIncrease) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { isIncrease = false },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (!isIncrease) MaterialTheme.colorScheme.primary else Color.Transparent
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "▼ Discount (-)",
                                color = if (!isIncrease) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = adjustmentType == "PERCENT",
                            onClick = { adjustmentType = "PERCENT" },
                            label = { Text("Percentage (%)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        FilterChip(
                            selected = adjustmentType == "FIXED",
                            onClick = { adjustmentType = "FIXED" },
                            label = { Text("Fixed PKR (Rs)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = adjustmentValueStr,
                        onValueChange = { adjustmentValueStr = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text(if (adjustmentType == "PERCENT") "Surge Percentage (e.g. 5%)" else "Fixed PKR (e.g. 100)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Impact Preview
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Summary of Batch Operation:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            val sign = if (isIncrease) "+" else "-"
                            val unitStr = if (adjustmentType == "PERCENT") "%" else " PKR"
                            Text(
                                text = "• Will apply $sign$adjustmentValueStr$unitStr to $affectedItemsCount items in '${selectedCategory.displayName}'",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val value = adjustmentValueStr.toDoubleOrNull()
                            if (value == null || !value.isFinite() || value <= 0.0 ||
                                (adjustmentType == "PERCENT" && value > 500.0) ||
                                (adjustmentType == "FIXED" && value > 1_000_000.0)
                            ) {
                                Toast.makeText(context, "Please enter a valid bounded value", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            val finalPercentage = if (adjustmentType == "PERCENT") (if (isIncrease) value else -value) else 0.0
                            val finalFixed = if (adjustmentType == "FIXED") (if (isIncrease) value else -value) else 0.0

                            viewModel.batchAdjustRates(
                                context = context,
                                category = selectedCategory,
                                percentageChange = finalPercentage,
                                fixedPkrChange = finalFixed
                            )
                            Toast.makeText(context, "Batch rate update applied to $affectedItemsCount items!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("apply_batch_adjustment_btn")
                    ) {
                        Text("Apply Batch Update", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// SECTION 4: MANDI CITY MARGINS
// -------------------------------------------------------------
@Composable
private fun AdminCityMarginsSection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val cityMultipliers by viewModel.cityMultipliers.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🏙️ REGIONAL MANDI MULTIPLIERS",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Configure pricing variances across major scrap trade hubs in Pakistan (e.g. 1.02 = +2% premium for Karachi port shipping).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(MandiCity.values()) { city ->
            val currentMult = cityMultipliers[city] ?: 1.0
            var textVal by remember(currentMult) { mutableStateOf(currentMult.toString()) }

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(city.cityName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(city.marketName, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = textVal,
                            onValueChange = { textVal = it },
                            modifier = Modifier.width(80.dp),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                val dbl = com.example.util.InputSanitizer.parseCityMultiplier(textVal)
                                if (dbl == null) {
                                    Toast.makeText(context, "Enter a valid multiplier (0.50 to 2.00)", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                viewModel.updateCityMultiplier(context, city, dbl)
                                Toast.makeText(context, "${city.cityName} multiplier set to $dbl", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Text("Set", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// SECTION 5: SECURITY, BACKUP & SYSTEM RESET
// -------------------------------------------------------------
@Composable
private fun AdminSecuritySection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }
    val partnerAdmins by viewModel.partnerAdmins.collectAsState()
    val currentUser = remember { runCatching { Firebase.auth.currentUser }.getOrNull() }

    var partnerUidInput by remember { mutableStateOf("") }
    var partnerEmailInput by remember { mutableStateOf("") }
    var partnerLabelInput by remember { mutableStateOf("") }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🔐 ADMIN GOOGLE ACCOUNT",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Sirf authorized Admin Google accounts hi live Mandi rates, business profile aur Khata edit kar sakte hain. Customers bina login direct app use karte hain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = currentUser?.email ?: "Signed in Admin",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "UID: ${currentUser?.uid ?: "-"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val uid = currentUser?.uid.orEmpty()
                                if (uid.isNotBlank()) {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Admin UID", uid))
                                    Toast.makeText(context, "Admin UID copied!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy UID", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.lockAdminMode(context, credentialManager, coroutineScope)
                                Toast.makeText(context, "Admin signed out & locked", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sign Out & Lock", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "👥 PARTNER ADMIN ACCESS (/admins)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Apne partner dealer ka Firebase UID add karein taa-k wo bhi apne Google account se Admin Panel khol sakein.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = partnerUidInput,
                        onValueChange = { partnerUidInput = it },
                        label = { Text("Partner Firebase UID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = partnerEmailInput,
                        onValueChange = { partnerEmailInput = it },
                        label = { Text("Partner Google Email (Optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = partnerLabelInput,
                        onValueChange = { partnerLabelInput = it },
                        label = { Text("Partner Label (e.g. Ali Shan)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (partnerUidInput.isBlank()) {
                                Toast.makeText(context, "Please enter Partner Firebase UID", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.grantPartnerAdminAccess(
                                    context = context,
                                    partnerUid = partnerUidInput.trim(),
                                    partnerEmail = partnerEmailInput.trim(),
                                    label = partnerLabelInput.trim()
                                )
                                partnerUidInput = ""
                                partnerEmailInput = ""
                                partnerLabelInput = ""
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Grant Partner Admin Access", fontWeight = FontWeight.Bold)
                    }

                    if (partnerAdmins.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Authorized Partner Admins (${partnerAdmins.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        partnerAdmins.forEach { admin ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = admin.label.ifBlank { "Partner Admin" },
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        if (admin.email.isNotBlank()) {
                                            Text(
                                                text = admin.email,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "UID: ${admin.uid}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.revokePartnerAdminAccess(context, admin.uid) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Revoke Partner Admin",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "📋 BACKUP RATES & REPORTERS",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Copy the full current rates catalog to clipboard as text/JSON backup.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            val rates = viewModel.allRates.value
                            val sb = StringBuilder()
                            sb.append("=== MALIK MOBILE IC SCRAP RATES ===\n")
                            rates.forEach { item ->
                                sb.append("${item.name} (${item.urduName}): Rs. ${item.pricePkr.toInt()} / ${item.unit}\n")
                            }
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Scrap Rates Backup", sb.toString()))
                            Toast.makeText(context, "Rates copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Catalog Backup to Clipboard")
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "⚠️ FACTORY RESET RATES",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Restore all scrap rates and city margins to the original official mandi baseline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showResetConfirmDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset All Rates to Defaults", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Reset to Mandi Defaults?") },
            text = { Text("This will discard any custom rate items and pricing adjustments. Are you sure?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetRatesToDefault(context)
                        showResetConfirmDialog = false
                        Toast.makeText(context, "Rates restored to default baseline", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Confirm Reset", color = MaterialTheme.colorScheme.onPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// -------------------------------------------------------------
// HELPER DIALOGS (ADD & EDIT SCRAP RATE ITEMS)
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditRateItemDialog(
    item: ScrapRateItem,
    onDismiss: () -> Unit,
    onSave: (ScrapRateItem) -> Unit
) {
    var name by remember { mutableStateOf(item.name) }
    var urduName by remember { mutableStateOf(item.urduName) }
    var priceStr by remember { mutableStateOf(item.pricePkr.toString()) }
    var unit by remember { mutableStateOf(item.unit) }
    var changeStr by remember { mutableStateOf(item.changePkr.toString()) }
    var lowStr by remember { mutableStateOf(item.lowRangePkr.toString()) }
    var highStr by remember { mutableStateOf(item.highRangePkr.toString()) }
    var grade by remember { mutableStateOf(item.purityOrGrade) }
    var description by remember { mutableStateOf(item.description) }
    var isHotDemand by remember { mutableStateOf(item.isHotDemand) }
    var isFeatured by remember { mutableStateOf(item.isFeatured) }
    var category by remember { mutableStateOf(item.category) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Rate: ${item.name.take(20)}...", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("English Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = urduName,
                    onValueChange = { urduName = it },
                    label = { Text("Urdu Name (اردو نام)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("Rate (PKR)") },
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lowStr,
                        onValueChange = { lowStr = it },
                        label = { Text("Low PKR") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = highStr,
                        onValueChange = { highStr = it },
                        label = { Text("High PKR") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("Grade / Purity") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isHotDemand, onCheckedChange = { isHotDemand = it })
                    Text("Hot Demand Badge", fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rawP = priceStr.toDoubleOrNull()
                    if (rawP == null || !rawP.isFinite() || rawP <= 0.0) return@Button
                    val p = com.example.util.InputSanitizer.safeFiniteDouble(rawP, fallback = item.pricePkr, min = 1.0)
                    val c = com.example.util.InputSanitizer.safeFiniteDouble(
                        changeStr.toDoubleOrNull() ?: item.changePkr,
                        fallback = item.changePkr,
                        min = -10_000_000.0,
                        max = 10_000_000.0
                    )
                    val l = com.example.util.InputSanitizer.safeFiniteDouble(
                        lowStr.toDoubleOrNull() ?: p,
                        fallback = p,
                        min = 0.0,
                        max = p
                    )
                    val h = com.example.util.InputSanitizer.safeFiniteDouble(
                        highStr.toDoubleOrNull() ?: p,
                        fallback = p,
                        min = l
                    )
                    onSave(
                        item.copy(
                            name = name.trim().ifBlank { item.name }.take(200),
                            urduName = urduName.trim().take(250),
                            category = category,
                            pricePkr = p,
                            unit = unit.trim().ifBlank { "Piece" }.take(40),
                            changePkr = c,
                            lowRangePkr = l,
                            highRangePkr = h,
                            purityOrGrade = grade.trim().take(140),
                            description = description.trim().take(1000),
                            isHotDemand = isHotDemand,
                            isFeatured = isFeatured
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AddRateItemDialog(
    onDismiss: () -> Unit,
    onAdd: (ScrapRateItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var urduName by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("Piece") }
    var lowStr by remember { mutableStateOf("") }
    var highStr by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("Grade A") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(ScrapCategory.MOBILES) }
    var showCatDropdown by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Scrap Item", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name (English)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = urduName,
                    onValueChange = { urduName = it },
                    label = { Text("Urdu Name (اردو نام)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category selector
                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCatDropdown = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Category: ${category.displayName}", fontWeight = FontWeight.Medium, fontSize = 12.sp)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }

                    DropdownMenu(
                        expanded = showCatDropdown,
                        onDismissRequest = { showCatDropdown = false }
                    ) {
                        ScrapCategory.values().filter { it != ScrapCategory.ALL }.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.iconEmoji} ${cat.displayName}") },
                                onClick = {
                                    category = cat
                                    showCatDropdown = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("Rate (PKR)") },
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lowStr,
                        onValueChange = { lowStr = it },
                        label = { Text("Low Range") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = highStr,
                        onValueChange = { highStr = it },
                        label = { Text("High Range") },
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("Grade / Purity") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rawP = priceStr.toDoubleOrNull()
                    if (name.isBlank() || rawP == null || !rawP.isFinite() || rawP <= 0.0) {
                        return@Button
                    }
                    val p = com.example.util.InputSanitizer.safeFiniteDouble(rawP, min = 1.0)
                    val l = com.example.util.InputSanitizer.safeFiniteDouble(
                        lowStr.toDoubleOrNull() ?: p,
                        fallback = p,
                        min = 0.0,
                        max = p
                    )
                    val h = com.example.util.InputSanitizer.safeFiniteDouble(
                        highStr.toDoubleOrNull() ?: p,
                        fallback = p,
                        min = l
                    )
                    onAdd(
                        ScrapRateItem(
                            id = "custom_" + System.currentTimeMillis(),
                            name = name.trim().take(200),
                            urduName = urduName.trim().take(250),
                            category = category,
                            pricePkr = p,
                            unit = unit.trim().ifBlank { "Piece" }.take(40),
                            changePkr = 0.0,
                            lowRangePkr = l,
                            highRangePkr = h,
                            purityOrGrade = grade.trim().take(140),
                            description = description.trim().take(1000),
                            isFeatured = true,
                            isHotDemand = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Add Item", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AdminSettingsSection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val isUrdu by viewModel.isUrdu.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val showUrduSubtitles by viewModel.showUrduSubtitles.collectAsState()
    val showPriceSpread by viewModel.showPriceSpread.collectAsState()
    val compactNumbers by viewModel.compactNumbers.collectAsState()
    val preferredDealer by viewModel.preferredDealer.collectAsState()
    val hapticFeedbackEnabled by viewModel.hapticFeedbackEnabled.collectAsState()
    val priceAlertsEnabled by viewModel.priceAlertsEnabled.collectAsState()
    val remoteRelease by viewModel.remoteReleaseConfig.collectAsState()

    var versionCodeStr by remember(remoteRelease.latestVersionCode) {
        val suggestedCode = if (remoteRelease.isUpdateAvailable()) {
            remoteRelease.latestVersionCode
        } else {
            com.example.BuildConfig.VERSION_CODE + 1
        }
        mutableStateOf(suggestedCode.toString())
    }
    var versionName by remember(remoteRelease.latestVersionName) {
        val suggestedName = if (remoteRelease.isUpdateAvailable()) {
            remoteRelease.latestVersionName
        } else {
            com.example.BuildConfig.VERSION_NAME
        }
        mutableStateOf(suggestedName)
    }
    var updateMessage by remember(remoteRelease.updateMessage) {
        mutableStateOf(remoteRelease.updateMessage)
    }
    var downloadUrl by remember(remoteRelease.updateDownloadUrl) {
        mutableStateOf(remoteRelease.updateDownloadUrl)
    }
    var isForceUpdate by remember(remoteRelease.isForceUpdate) {
        mutableStateOf(remoteRelease.isForceUpdate)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 🚀 LIVE APP VERSION PUBLISHER (Notify Customers When a New App Version Launches)
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (remoteRelease.isUpdateAvailable()) EmeraldPrimary else MaterialTheme.colorScheme.outline
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "🚀 Publish Live App Update",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "Now v${com.example.BuildConfig.VERSION_NAME} (${com.example.BuildConfig.VERSION_CODE})",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "نیا APK یا ورژن ریلیز کرنے کے بعد یہاں نیا بلڈ نمبر شائع کریں — پرانے ورژن والے تمام کسٹمرز کو ایپ میں فوراً اپڈیٹ الرٹ اور بٹن دکھائی دے گا۔",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (remoteRelease.isUpdateAvailable()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldPrimary.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "LIVE ALERT ACTIVE: v${remoteRelease.latestVersionName} (Build ${remoteRelease.latestVersionCode}) • ${if (remoteRelease.isForceUpdate) "Mandatory" else "Optional"}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = versionCodeStr,
                            onValueChange = { next -> versionCodeStr = next.filter { it.isDigit() }.take(6) },
                            label = { Text("New Build Code", fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_update_version_code_input")
                        )
                        OutlinedTextField(
                            value = versionName,
                            onValueChange = { versionName = it.take(32) },
                            label = { Text("Version Name (e.g. 2.6)", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("admin_update_version_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = updateMessage,
                        onValueChange = { updateMessage = it.take(600) },
                        label = { Text("Update Notes for Customers (English / Urdu)") },
                        placeholder = { Text("New rates catalog, faster scanner & bug fixes...") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_update_message_input")
                    )

                    OutlinedTextField(
                        value = downloadUrl,
                        onValueChange = { downloadUrl = it.take(500) },
                        label = { Text("https:// Play Store or APK Link (Optional)") },
                        placeholder = { Text("Leave blank to request APK on WhatsApp") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_update_url_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Force Required Update (لازمی اپڈیٹ)", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Prevent customers from dismissing until updated",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isForceUpdate,
                            onCheckedChange = { isForceUpdate = it },
                            modifier = Modifier.testTag("admin_update_force_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val code = versionCodeStr.toIntOrNull() ?: 0
                                viewModel.publishRemoteAppUpdate(
                                    context = context,
                                    versionCode = code,
                                    versionName = versionName,
                                    message = updateMessage,
                                    downloadUrl = downloadUrl,
                                    isForceUpdate = isForceUpdate
                                ) { _, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_publish_app_update_btn")
                        ) {
                            Text(
                                text = "🚀 Publish Update",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.clearRemoteAppUpdate(context) { _, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("admin_clear_app_update_btn")
                        ) {
                            Text(
                                text = "Clear",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "🌐 App Language (زبان کی تبدیلی)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Choose default language for navigation, rate cards, and dealer actions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.setAppLanguage(com.example.data.model.AppLanguage.URDU, context)
                                Toast.makeText(context, "زبان اردو میں تبدیل کر دی گئی ہے", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isUrdu) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isUrdu) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🇵🇰 اردو (Urdu)", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.setAppLanguage(com.example.data.model.AppLanguage.ENGLISH, context)
                                Toast.makeText(context, "Language set to English", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isUrdu) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!isUrdu) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("🇬🇧 English", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🏙️ Default Mandi City (پسندیدہ منڈی)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Active: ${selectedCity.cityName} Mandi (${selectedCity.marketName})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MandiCity.values().forEach { city ->
                            val isCitySel = selectedCity == city
                            FilterChip(
                                selected = isCitySel,
                                onClick = {
                                    viewModel.setDefaultCity(city, context)
                                    Toast.makeText(context, "${city.cityName} Mandi selected", Toast.LENGTH_SHORT).show()
                                },
                                label = { Text(city.cityName) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "👤 Primary Dealer Contact (مرکزی رابطہ)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    com.example.data.model.PreferredDealer.values().forEach { dealer ->
                        val isD = preferredDealer == dealer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.setPreferredDealer(dealer, context)
                                    Toast.makeText(context, "${dealer.title} set as default", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "${dealer.title} (${dealer.urduTitle})",
                                    fontWeight = if (isD) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = if (isD) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Phone: ${dealer.phone} (WhatsApp)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Checkbox(checked = isD, onCheckedChange = { viewModel.setPreferredDealer(dealer, context) })
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "⚙️ Display Preferences & Feedback",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Urdu Subtitles on Scrap Parts", fontSize = 12.5.sp)
                        Switch(
                            checked = showUrduSubtitles,
                            onCheckedChange = { viewModel.setShowUrduSubtitles(it, context) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Daily Price High/Low Spread", fontSize = 12.5.sp)
                        Switch(
                            checked = showPriceSpread,
                            onCheckedChange = { viewModel.setShowPriceSpread(it, context) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Compact Number Format (e.g. 18.5k)", fontSize = 12.5.sp)
                        Switch(
                            checked = compactNumbers,
                            onCheckedChange = { viewModel.setCompactNumbers(it, context) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Tactile Vibration on Click", fontSize = 12.5.sp)
                        Switch(
                            checked = hapticFeedbackEnabled,
                            onCheckedChange = { viewModel.setHapticFeedbackEnabled(it, context) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Price Fluctuation Notifications", fontSize = 12.5.sp)
                        Switch(
                            checked = priceAlertsEnabled,
                            onCheckedChange = { viewModel.setPriceAlertsEnabled(it, context) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdminCustomerAnalyticsSection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val isUrdu by viewModel.isUrdu.collectAsState()
    val analytics by viewModel.customerAnalytics.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("admin_customer_analytics_list"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Live Pulse Header Banner
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (analytics.onlineUsersNow > 0) Color(0xFF0F172A) else MaterialTheme.colorScheme.surface
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (analytics.onlineUsersNow > 0) Color(0xFF10B981) else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (analytics.onlineUsersNow > 0) Color(0xFF10B981) else Color(0xFF94A3B8))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isUrdu) "لائیو آن لائن کسٹمرز (LIVE)" else "LIVE ONLINE CUSTOMERS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (analytics.onlineUsersNow > 0) Color(0xFF34D399) else MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.5.sp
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
                                tint = if (analytics.onlineUsersNow > 0) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isUrdu) "${analytics.onlineUsersNow} کسٹمرز ابھی لائیو ہیں" else "${analytics.onlineUsersNow} Customers Online Now",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = if (analytics.onlineUsersNow > 0) Color.White else MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = if (isUrdu) {
                            "کل ${analytics.totalInstalledUsers} کسٹمرز کے پاس ایپ ہے • آخری 5 منٹ میں لائیو • سنک: ${analytics.lastRefreshedTime}"
                        } else {
                            "Total ${analytics.totalInstalledUsers} installs (Guest + Registered) • Active in past 5 min • Refreshed: ${analytics.lastRefreshedTime}"
                        },
                        fontSize = 11.sp,
                        color = if (analytics.onlineUsersNow > 0) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Metrics Bar: 4 Cards (Total Installs, Active Today, Online Users, Registered Numbers)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Card 1: Total Installs (Guest + Registered)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analytics_total_installs")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Smartphone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUrdu) "کل انسٹال شدہ" else "Total Installs",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${analytics.totalInstalledUsers}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isUrdu) "کل کسٹمر موبائلز" else "Guest + Signed-In",
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Card 2: Active Today
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analytics_active_today")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.People,
                                    contentDescription = null,
                                    tint = Color(0xFF059669),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUrdu) "آج کے کسٹمرز" else "Active Today",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${analytics.activeToday}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF059669)
                            )
                            Text(
                                text = if (isUrdu) "آج ایپ کھولی" else "Opened Today",
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Card 3: Online Right Now
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analytics_online_now")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FlashOn,
                                    contentDescription = null,
                                    tint = Color(0xFFEAB308),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUrdu) "ابھی لائیو" else "Online Now",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${analytics.onlineUsersNow}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFEAB308)
                            )
                            Text(
                                text = if (isUrdu) "ایپ میں موجود (5m)" else "In-app now (5m)",
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Card 4: Registered Customer Numbers
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("analytics_registered_numbers")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUrdu) "رجسٹرڈ نمبرز" else "Saved Numbers",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${analytics.registeredDealersCount}",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF2563EB)
                            )
                            Text(
                                text = if (isUrdu) "ڈیلر موبائل و دکان" else "Registered Dealers",
                                fontSize = 9.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 2B. App Notification Reach & Delivery Tracker Card
        item {
            val total = analytics.totalInstalledUsers
            val reachRatio = if (total > 0) (analytics.notificationsEnabledCount.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
            val reachPercent = (reachRatio * 100).toInt()
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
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
                                text = if (isUrdu) "🔔 ایپ نوٹیفکیشن صورتحال (Reach)" else "🔔 App Notification Reach",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldPrimary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "$reachPercent%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Receiving Alerts
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EmeraldPrimary.copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("analytics_notif_active")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isUrdu) "نوٹیفکیشن جا رہے ہیں" else "Alerts Active",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${analytics.notificationsEnabledCount} / $total",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = if (isUrdu) "بند / بلاک: ${analytics.notificationsBlockedCount}" else "Blocked/Off: ${analytics.notificationsBlockedCount}",
                                    fontSize = 9.5.sp,
                                    color = if (analytics.notificationsBlockedCount > 0) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.testTag("analytics_notif_blocked")
                                )
                            }
                        }

                        // Alerts Delivered
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF2563EB).copy(alpha = 0.08f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2563EB).copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("analytics_notif_delivered")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = if (isUrdu) "نوٹیفکیشن پہنچ چکے" else "Alerts Delivered",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${analytics.notificationsDeliveredCount}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF2563EB)
                                )
                                Text(
                                    text = if (isUrdu) "ڈیوائسز پر الرٹ آیا" else "Confirmed Devices",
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

                    Text(
                        text = if (isUrdu) {
                            "جن کسٹمرز کے پاس 🔔 آن ہے ان سب کو آپ کے ریٹ اپڈیٹ اور منڈی اعلان نوٹیفکیشن فوراً جا رہے ہیں۔"
                        } else {
                            "Devices with 🔔 ON automatically receive live rate updates and admin announcements."
                        },
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 3. Network & SIM Breakdown Card
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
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
                                text = if (isUrdu) "📶 کسٹمرز نیٹ ورک و سم (SIM / Network)" else "📶 SIM & Network Distribution",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    if (analytics.networkBreakdown.isEmpty()) {
                        Text(
                            text = if (isUrdu) "کوئی نیٹ ورک ڈیٹا ابھی موجود نہیں ہے" else "No network data recorded yet.",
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
                                    color = badgeColor.copy(alpha = 0.1f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeColor.copy(alpha = 0.3f)),
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = networkName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColor
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(badgeColor)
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
                }
            }
        }

        // 4. City Breakdown Card
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isUrdu) "🏙️ منڈیوں / شہروں کے مطابق کسٹمرز" else "🏙️ Mandi Cities Distribution",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (analytics.cityBreakdown.isEmpty()) {
                        Text(
                            text = if (isUrdu) "ابھی تک کوئی شہر کا ڈیٹا ریکارڈ نہیں ہوا" else "No city activity recorded yet.",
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
                            analytics.cityBreakdown.forEach { (city, count) ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.clip(RoundedCornerShape(10.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = city, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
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
                }
            }
        }

        // 5. Privacy & Number Sync Explanation Banner
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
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
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = if (isUrdu) "موبائل نمبر اور نیٹ ورک کیسے کام کرتا ہے؟" else "How Customer Network & Phone Works",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isUrdu)
                                "اینڈرائیڈ اور پلے سٹور سکیورٹی پالیسی کے تحت سم نمبر خودکار چوری کرنا منع ہے۔ کسٹمرز جب ایپ کی سیٹنگز سے اپنا موبائل نمبر اور دکان کا نام درج کرتے ہیں تو وہ یہاں ڈائریکٹ کال اور واٹس ایپ بٹن کے ساتھ ظاہر ہو جاتا ہے۔ نیٹ ورک (Jazz, Zong, Wi-Fi) خودکار طور پر لائیو ڈیٹیکٹ ہوتا ہے۔"
                            else
                                "Android OS privacy safeguards prevent silent phone extraction. When customers save their contact info in Settings, their name and number appear here with 1-tap Call and WhatsApp buttons. Network operator (Jazz, Zong, Wi-Fi) is detected live automatically.",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // 6. Recent Customer Devices List Header
        item {
            Text(
                text = if (isUrdu) "📋 لائیو کسٹمر ڈیوائسز اور رابطے (Live Devices & Contacts)" else "📋 Live Customer Devices & Contacts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (analytics.recentDevices.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isUrdu) "کسٹمرز کے ایپ کھولنے پر ڈیٹا یہاں لائیو نظر آئے گا..." else "Customer device data will appear here as users open the app...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(analytics.recentDevices, key = { it.deviceId }) { device ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (device.isOnline) EmeraldPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (device.isOnline) EmeraldPrimary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Top Row: Model, City & Online Status
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = device.deviceModel,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "• ${device.city}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = "ID: ${device.deviceId.take(8)}... | v${device.appVersion} | ${if (device.language == "ur") "Urdu" else "English"}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (device.isOnline) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                val offlineTimeText = when {
                                    device.lastActiveAgoMinutes <= 0L -> if (isUrdu) "ابھی" else "Just now"
                                    device.lastActiveAgoMinutes < 60L -> "${device.lastActiveAgoMinutes}m ago"
                                    device.lastActiveAgoMinutes < 1440L -> "${device.lastActiveAgoMinutes / 60}h ago"
                                    else -> "${device.lastActiveAgoMinutes / 1440}d ago"
                                }
                                Text(
                                    text = if (device.isOnline) {
                                        if (isUrdu) "آن لائن" else "Online"
                                    } else {
                                        offlineTimeText
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (device.isOnline) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Middle Row: Network, Notification Reach & Guest/Signed-In Badges
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (device.networkInfo.contains("Wi-Fi", ignoreCase = true)) Icons.Default.Wifi else Icons.Default.SignalCellularAlt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = device.networkInfo,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            val notifChipColor = when {
                                device.notificationsEnabled -> EmeraldPrimary
                                !device.notificationPermissionGranted -> Color(0xFFDC2626)
                                else -> Color(0xFFD97706)
                            }
                            val notifLabel = when {
                                device.notificationsEnabled -> if (isUrdu) "🔔 الرٹس آن" else "🔔 Alerts ON"
                                !device.notificationPermissionGranted -> if (isUrdu) "🔕 پرمیشن بند" else "🔕 OS Blocked"
                                else -> if (isUrdu) "🔕 سوئچ بند" else "🔕 Alerts Off"
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = notifChipColor.copy(alpha = 0.12f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, notifChipColor.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (device.notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                        contentDescription = null,
                                        tint = notifChipColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = notifLabel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = notifChipColor
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (device.isGuestDevice) Color(0xFF64748B).copy(alpha = 0.12f) else Color(0xFF2563EB).copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = if (device.isGuestDevice) {
                                        if (isUrdu) "کسٹمر ایپ" else "Customer App"
                                    } else {
                                        if (isUrdu) "سائن ان" else "Signed-In"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (device.isGuestDevice) Color(0xFF475569) else Color(0xFF2563EB),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }

                            if (device.lastNotificationAt > 0L) {
                                val lastAlertFormatted = remember(device.lastNotificationAt) {
                                    java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.getDefault())
                                        .format(java.util.Date(device.lastNotificationAt))
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF2563EB).copy(alpha = 0.10f)
                                ) {
                                    Text(
                                        text = if (isUrdu) "آخری الرٹ: $lastAlertFormatted" else "Last Alert: $lastAlertFormatted",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF1D4ED8),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        // Bottom Row: Customer Name, Phone & Quick Contact Buttons
                        if (device.customerPhone.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = device.customerName.ifBlank { "Registered Customer" },
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Text(
                                            text = "📞 ${device.customerPhone}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EmeraldPrimary
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        // Quick Call Button
                                        IconButton(
                                            onClick = {
                                                val safePhone = com.example.util.InputSanitizer.sanitizeDialPhone(device.customerPhone)
                                                if (safePhone.isBlank()) {
                                                    Toast.makeText(context, "Invalid customer phone number", Toast.LENGTH_SHORT).show()
                                                    return@IconButton
                                                }
                                                try {
                                                    val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", safePhone, null))
                                                    context.startActivity(intent)
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "Phone: $safePhone", Toast.LENGTH_SHORT).show()
                                                }
                                            },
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
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }

                                        // Quick WhatsApp Button
                                        IconButton(
                                            onClick = {
                                                try {
                                                    val waNumber = com.example.util.InputSanitizer.normalizeWhatsAppNumber(
                                                        device.customerPhone,
                                                        com.example.data.repository.ScrapRepository.DEALER_WHATSAPP_1
                                                    )
                                                    val uri = Uri.parse("https://wa.me/$waNumber?text=Assalam-o-Alaikum!%20Malik%20Mobile%20IC%20Scrap%20Dealers%20Pakpattan%20here.")
                                                    val intent = Intent(Intent.ACTION_VIEW, uri)
                                                    context.startActivity(intent)
                                                } catch (e: Exception) {
                                                    Toast.makeText(context, "WhatsApp unavailable", Toast.LENGTH_SHORT).show()
                                                }
                                            },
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
                                                    imageVector = Icons.Default.Chat,
                                                    contentDescription = "WhatsApp Customer",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = if (isUrdu) "⚠️ کسٹمر نمبر: سیٹنگز میں ابھی درج نہیں کیا گیا (Unregistered)" else "⚠️ Contact: Unregistered (User hasn't entered phone in settings yet)",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
