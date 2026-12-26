package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.ScrapRepository
import com.example.ui.WhatsAppScanPermissionActivity
import com.example.ui.components.BatchIcValuationDialog
import com.example.ui.components.CameraChipScannerDialog
import com.example.ui.components.EarbudVoiceGbDialog
import com.example.ui.components.IcAdminOcrAndShardDialog
import com.example.ui.components.IcCompareAndCrossRefDialog
import com.example.ui.components.IcConfidenceAndMetaRow
import com.example.ui.components.IcSafetyAlertsBanner
import com.example.ui.components.IcTopCandidatesStrip
import com.example.ui.components.LaptopModelLookupPanel
import com.example.ui.components.PhoneModelLookupPanel
import com.example.data.repository.IcDecoderIntelligence
import com.example.data.repository.IcOcrCorrectionStore
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FastMotion
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.viewmodel.OnlineIcSearchState
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.VoiceAnnouncer
import com.example.util.WhatsAppOverlayHelper
import java.util.Locale

private val CAP_16GB_REGEX = Regex("""\b16\s*GB\b""")
private val CAP_32GB_REGEX = Regex("""\b32\s*GB\b""")
private val CAP_64GB_REGEX = Regex("""\b64\s*GB\b""")
private val CAP_128GB_REGEX = Regex("""\b128\s*GB\b""")
private val CAP_256GB_REGEX = Regex("""\b256\s*GB\b""")
private val CAP_512GB_PLUS_REGEX = Regex("""\b(512\s*GB|1\s*TB|2\s*TB)\b""")
private val WhatsAppBubbleCyan = Color(0xFF0284C7)

@Composable
fun IcCheckerScreen(
    viewModel: ScrapViewModel,
    onNavigateToCalculator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val query by viewModel.icQuery.collectAsStateWithLifecycle()
    val decoded by viewModel.decodedChip.collectAsStateWithLifecycle()
    val isUrdu by viewModel.isUrdu.collectAsStateWithLifecycle()
    val allRates by viewModel.allRates.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    val onlineSearchState by viewModel.onlineIcSearchState.collectAsStateWithLifecycle()
    val learnedChipsVersion by viewModel.learnedChipsRevision.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()
    val simpleCustomerMode by viewModel.simpleCustomerMode.collectAsStateWithLifecycle()
    val isSimpleView = !isAdminMode && simpleCustomerMode
    val cloudSavedChipCodes by viewModel.cloudSavedChipCodes.collectAsStateWithLifecycle()
    val cloudSavingChipCode by viewModel.cloudSavingChipCode.collectAsStateWithLifecycle()
    val isWhatsAppBubbleRunning by WhatsAppOverlayHelper.isBubbleRunning.collectAsStateWithLifecycle()
    val hideIcSearchRates by viewModel.hideIcSearchRates.collectAsStateWithLifecycle()
    val remoteReleaseConfig by viewModel.remoteReleaseConfig.collectAsStateWithLifecycle()
    val showIcSearchRates = if (isAdminMode) {
        !hideIcSearchRates
    } else {
        !hideIcSearchRates && !remoteReleaseConfig.hideIcSearchRatesForCustomers
    }

    val normalizedQuery = remember(query) {
        IcDecoderIntelligence.cleanLaserMarkingText(query).cleanedPartNumber
            .ifBlank { query.trim().uppercase(Locale.ROOT).replace(" ", "") }
    }

    val liveReport = remember(query, decoded, allRates, learnedChipsVersion) {
        if (query.trim().length >= 3) {
            val baseReport = IcDecoderEngine.decodeDetailed(query)
            baseReport.copy(
                primaryChip = IcDecoderEngine.applyLiveRates(baseReport.primaryChip),
                candidates = baseReport.candidates.map { it.copy(chip = IcDecoderEngine.applyLiveRates(it.chip)) },
                crossReferences = baseReport.crossReferences.map { IcDecoderEngine.applyLiveRates(it) }
            )
        } else {
            null
        }
    }

    val liveDecoded = remember(liveReport, decoded, allRates, learnedChipsVersion) {
        when {
            liveReport != null -> liveReport.primaryChip
            decoded.partNumber.isNotBlank() -> IcDecoderEngine.applyLiveRates(decoded)
            else -> decoded
        }
    }

    var icSubTab by remember { mutableStateOf(0) } // 0: IC Decoder & Scan, 1: Mobile -> IC, 2: Laptop Intel/Non-Intel DB
    var showSimpleFilters by remember { mutableStateOf(false) }
    val showExpandedIcControls = !isSimpleView || showSimpleFilters
    var showScannerDialog by remember { mutableStateOf(false) }
    val pendingScannerLaunch by viewModel.pendingScannerLaunch.collectAsStateWithLifecycle()
    LaunchedEffect(pendingScannerLaunch) {
        if (pendingScannerLaunch) {
            icSubTab = 0
            showScannerDialog = true
            viewModel.consumePendingScannerLaunch()
        }
    }
    var showBatchValuatorDialog by remember { mutableStateOf(false) }
    var showEarbudVoiceDialog by remember { mutableStateOf(false) }
    var showOcrShardDialog by remember { mutableStateOf(false) }
    var compareBaseChip by remember { mutableStateOf<DecodedIcChip?>(null) }
    var detailedChipToShow by remember { mutableStateOf<DecodedIcChip?>(null) }

    // Fast Filtering States
    var selectedFamilyFilter by remember { mutableStateOf("ALL") }
    var selectedCapacityFilter by remember { mutableStateOf("ALL") }
    var selectedBrandFilter by remember { mutableStateOf("All Brands") }
    var selectedSortOrder by remember { mutableStateOf(IcDecoderEngine.IcSortOrder.NEWEST_FIRST) }

    val allBrands = remember {
        listOf(
            "All Brands", "Samsung", "SK Hynix", "Micron", "Kioxia", "Toshiba",
            "SanDisk", "Kingston", "FORESEE", "YMTC", "BIWIN", "Hosin",
            "CXMT", "Rayson", "SCY", "Nanya", "Elpida",
            "Apple", "Qualcomm", "MediaTek", "Exynos", "Google Tensor", "Unisoc", "HiSilicon", "Intel",
            "Winbond", "Macronix", "GigaDevice", "ISSI",
            "Texas Instruments", "Southchip", "Silergy", "Skyworks", "Qorvo",
            "Broadcom", "Murata", "NXP", "Cirrus Logic", "STMicro", "Realtek",
            "Silicon Motion", "Phison"
        )
    }

    val dbStats = remember(learnedChipsVersion, allRates) {
        IcDecoderEngine.getDatabaseStats()
    }

    // Pre-cache sorted chip list so typing in search never re-sorts 1,600+ records per keystroke
    val allCachedChips = remember(selectedSortOrder, allRates, learnedChipsVersion) {
        IcDecoderEngine.getFilteredChips(sortOrder = selectedSortOrder)
    }

    // Filtered IC List (Instant, fast, synced with pre-cached live GB Mandi rates + learned chips)
    val filteredChips = remember(selectedFamilyFilter, selectedCapacityFilter, selectedBrandFilter, query, allCachedChips) {
        val q = query.trim().lowercase(Locale.ROOT)
        val allCached = allCachedChips
        val baseList = when (selectedFamilyFilter) {
            "EMMC" -> allCached.filter {
                it.chipType.contains("eMMC", ignoreCase = true) ||
                    it.partNumber.startsWith("KLM", ignoreCase = true) ||
                    it.partNumber.startsWith("THGBM", ignoreCase = true) ||
                    it.partNumber.startsWith("YMEC", ignoreCase = true)
            }
            "eMCP" -> allCached.filter {
                it.chipType.contains("MCP", ignoreCase = true) ||
                    it.bgaPackage.contains("254") ||
                    it.bgaPackage.contains("221")
            }
            "UFS" -> allCached.filter {
                it.chipType.contains("UFS", ignoreCase = true) ||
                    it.partNumber.startsWith("KM8V", ignoreCase = true) ||
                    it.partNumber.startsWith("KM8X", ignoreCase = true) ||
                    it.partNumber.startsWith("KLUDG", ignoreCase = true) ||
                    it.partNumber.startsWith("KLUEG", ignoreCase = true) ||
                    it.partNumber.startsWith("HN8", ignoreCase = true) ||
                    it.partNumber.startsWith("YMUS", ignoreCase = true) ||
                    it.partNumber.startsWith("FEUD", ignoreCase = true)
            }
            "RAM" -> allCached.filter {
                it.chipType.contains("LPDDR", ignoreCase = true) ||
                    it.chipType.contains("DDR3", ignoreCase = true) ||
                    it.chipType.contains("SDRAM", ignoreCase = true) ||
                    it.chipType.contains("DRAM", ignoreCase = true) ||
                    it.romCapacity.contains("DRAM", ignoreCase = true) ||
                    it.romCapacity.contains("Discrete RAM", ignoreCase = true) ||
                    it.partNumber.startsWith("K3", ignoreCase = true) ||
                    it.partNumber.startsWith("CXDB", ignoreCase = true) ||
                    it.partNumber.startsWith("MT62", ignoreCase = true) ||
                    it.partNumber.startsWith("NT6", ignoreCase = true) ||
                    it.partNumber.startsWith("NT5", ignoreCase = true) ||
                    it.partNumber.startsWith("EDF", ignoreCase = true) ||
                    it.partNumber.startsWith("EDB", ignoreCase = true)
            }
            "LAPTOP" -> allCached.filter {
                it.deviceCategory.contains("Laptop", ignoreCase = true) ||
                    it.deviceCategory.contains("MacBook", ignoreCase = true) ||
                    it.deviceCategory.contains("BIOS", ignoreCase = true) ||
                    it.chipType.contains("SSD Controller", ignoreCase = true) ||
                    it.chipType.contains("Audio Codec", ignoreCase = true) ||
                    it.chipType.contains("Ethernet", ignoreCase = true)
            }
            "CPU" -> allCached.filter {
                it.chipType.contains("SoC", ignoreCase = true) ||
                    it.chipType.contains("Processor", ignoreCase = true) ||
                    it.bgaPackage.contains("CPU", ignoreCase = true)
            }
            "PMIC_RF" -> allCached.filter {
                it.deviceCategory.contains("PMIC", ignoreCase = true) ||
                    it.deviceCategory.contains("RF", ignoreCase = true) ||
                    it.chipType.contains("PMIC", ignoreCase = true) ||
                    it.chipType.contains("Charging", ignoreCase = true) ||
                    it.chipType.contains("Transceiver", ignoreCase = true) ||
                    it.chipType.contains("Amplifier", ignoreCase = true) ||
                    it.chipType.contains("NFC", ignoreCase = true) ||
                    it.chipType.contains("Wi-Fi", ignoreCase = true) ||
                    it.chipType.contains("Modem", ignoreCase = true) ||
                    it.chipType.contains("Haptic", ignoreCase = true) ||
                    it.chipType.contains("USB", ignoreCase = true)
            }
            else -> allCached
        }

        val capFilteredList = if (selectedCapacityFilter == "ALL") {
            baseList
        } else {
            baseList.filter { chip ->
                val capText = "${chip.romCapacity} ${chip.ramCapacity}".uppercase(Locale.ROOT)
                when (selectedCapacityFilter) {
                    "16GB" -> CAP_16GB_REGEX.containsMatchIn(capText)
                    "32GB" -> CAP_32GB_REGEX.containsMatchIn(capText)
                    "64GB" -> CAP_64GB_REGEX.containsMatchIn(capText)
                    "128GB" -> CAP_128GB_REGEX.containsMatchIn(capText)
                    "256GB" -> CAP_256GB_REGEX.containsMatchIn(capText)
                    "512GB+" -> CAP_512GB_PLUS_REGEX.containsMatchIn(capText)
                    else -> true
                }
            }
        }

        if (selectedBrandFilter == "All Brands" && q.isEmpty()) {
            capFilteredList
        } else {
            capFilteredList.filter { chip ->
                val matchBrand = selectedBrandFilter == "All Brands" ||
                    chip.manufacturer.contains(selectedBrandFilter, ignoreCase = true) ||
                    (selectedBrandFilter == "Kioxia" && chip.manufacturer.contains("Toshiba", ignoreCase = true)) ||
                    (selectedBrandFilter == "STMicro" && chip.manufacturer.contains("STMicroelectronics", ignoreCase = true)) ||
                    (selectedBrandFilter == "Intel" && chip.manufacturer.contains("Intel Mobile", ignoreCase = true))
                val matchQuery = q.isEmpty() ||
                    chip.partNumber.contains(q, ignoreCase = true) ||
                    chip.manufacturer.contains(q, ignoreCase = true) ||
                    chip.romCapacity.contains(q, ignoreCase = true) ||
                    chip.ramCapacity.contains(q, ignoreCase = true) ||
                    chip.bgaPackage.contains(q, ignoreCase = true) ||
                    chip.chipType.contains(q, ignoreCase = true) ||
                    chip.typicalPhones.contains(q, ignoreCase = true) ||
                    (q.startsWith("cxdb8") && chip.partNumber.contains("cxdbb" + q.removePrefix("cxdb8"), ignoreCase = true))
                matchBrand && matchQuery
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Sub-Tab Switcher: IC Decoder & Scan | Phone Model -> IC | Laptop Intel/Non-Intel DB
        // Collapsed in Simple Customer View until "Filters & More" is tapped
        if (showExpandedIcControls || icSubTab != 0) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (icSubTab == 0) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, if (icSubTab == 0) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { icSubTab = 0 }
                        .testTag("ic_subtab_decoder")
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isUrdu) "🔌 ڈیکوڈر" else "🔌 IC Decoder",
                            fontSize = 11.5.sp,
                            fontWeight = if (icSubTab == 0) FontWeight.Bold else FontWeight.Medium,
                            color = if (icSubTab == 0) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (icSubTab == 1) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, if (icSubTab == 1) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { icSubTab = 1 }
                        .testTag("ic_subtab_phone_lookup")
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isUrdu) "📱 موبائل DB" else "📱 Mobile DB",
                            fontSize = 11.5.sp,
                            fontWeight = if (icSubTab == 1) FontWeight.Bold else FontWeight.Medium,
                            color = if (icSubTab == 1) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (icSubTab == 2) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, if (icSubTab == 2) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { icSubTab = 2 }
                        .testTag("ic_subtab_laptop_lookup")
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isUrdu) "💻 لیپ ٹاپ DB" else "💻 Laptop DB",
                            fontSize = 11.5.sp,
                            fontWeight = if (icSubTab == 2) FontWeight.Bold else FontWeight.Medium,
                            color = if (icSubTab == 2) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        }

        if (icSubTab == 1) {
            PhoneModelLookupPanel(
                isUrdu = isUrdu,
                onDecodePartNumber = { partNo ->
                    icSubTab = 0
                    viewModel.performIcSearch(partNo)
                },
                onAddStorageToLot = { decodedChip ->
                    viewModel.addDecodedIcToLot(decodedChip, 1.0)
                    onNavigateToCalculator()
                },
                onSendWhatsApp = { msg ->
                    viewModel.contactAliMalikWhatsApp(context, msg)
                }
            )
            return@Column
        }

        if (icSubTab == 2) {
            val cityRates = remember(allRates, selectedCity) {
                ScrapRepository.getRatesForCity(selectedCity)
            }
            LaptopModelLookupPanel(
                isUrdu = isUrdu,
                cityRates = cityRates,
                selectedCity = selectedCity,
                onDecodePartNumber = { partNo ->
                    icSubTab = 0
                    viewModel.performIcSearch(partNo)
                },
                onAddBoardRateToLot = { resolved ->
                    val linked = resolved.linkedBoardRateItem
                    if (linked != null) {
                        viewModel.addRateToLot(linked, 1.0)
                    } else {
                        viewModel.addCustomLotItem(
                            name = "${resolved.entry.modelName} (${resolved.entry.greenIcGrade.labelEn})",
                            unit = "KG",
                            pricePkr = resolved.liveBoardRatePerKgPkr,
                            quantity = 1.0,
                            deduction = 0.0
                        )
                    }
                    onNavigateToCalculator()
                },
                onSendWhatsApp = { msg ->
                    viewModel.contactAliMalikWhatsApp(context, msg)
                }
            )
            return@Column
        }

        // =========================================================================
        // 1. TOP COMPACT SEARCH BAR
        // =========================================================================
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // Search Input Box
                OutlinedTextField(
                    value = query,
                    onValueChange = { viewModel.onIcQueryChanged(it) },
                    placeholder = {
                        Text(
                            text = if (isUrdu) "آئی سی پارٹ نمبر یا ماڈل (e.g. KMQE, KM8V, 128G, UFS)..."
                                   else "Search IC Part # or Model (KMQE, KM8V, 128GB, UFS)...",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search IC",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty()) {
                                IconButton(
                                    onClick = { viewModel.onIcQueryChanged("") },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            // Optical Camera Scanner Button
                            IconButton(
                                onClick = { showScannerDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("scan_ic_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Laser Scanner",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            // Search Action Button
                            IconButton(
                                onClick = {
                                    keyboardController?.hide()
                                    viewModel.performIcSearch(query)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("submit_firestore_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cloud,
                                    contentDescription = "Query",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboardController?.hide()
                        viewModel.performIcSearch(query)
                    }),
                    singleLine = false,
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedIndicatorColor = EmeraldPrimary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("ic_input_field")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Brand / Company Quick Filter Pills (ALWAYS visible right under search bar, even in Simple View)
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ic_brand_filter_row"),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(allBrands, key = { it }) { brand ->
                        val isSelected = selectedBrandFilter == brand
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedBrandFilter = brand },
                            label = { Text(brand, fontSize = 11.sp, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary.copy(alpha = 0.14f),
                                selectedLabelColor = EmeraldPrimary,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.testTag(
                                "ic_brand_pill_${brand.lowercase(Locale.ROOT).replace(" ", "_")}"
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (isSimpleView) {
                    val collapsedFilterCount = listOf(
                        selectedFamilyFilter != "ALL",
                        selectedCapacityFilter != "ALL"
                    ).count { it }
                    val hasAnyFilter = collapsedFilterCount > 0 || selectedBrandFilter != "All Brands"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (showSimpleFilters || collapsedFilterCount > 0) EmeraldPrimary.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (showSimpleFilters || collapsedFilterCount > 0) EmeraldPrimary
                                else EmeraldPrimary.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showSimpleFilters = !showSimpleFilters }
                                .testTag("ic_simple_filters_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoFixHigh,
                                    contentDescription = if (showSimpleFilters) "Hide filters" else "Show filters and more",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when {
                                        showSimpleFilters && isUrdu -> "فلٹرز چھپائیں"
                                        showSimpleFilters -> "Hide Filters & DBs"
                                        isUrdu && collapsedFilterCount > 0 -> "مزید فلٹرز ($collapsedFilterCount)"
                                        isUrdu -> "مزید فلٹرز (موبائل/لیپ ٹاپ)"
                                        collapsedFilterCount > 0 -> "More Filters ($collapsedFilterCount) • DBs"
                                        else -> "Filters & More (Mobile/Laptop DB)"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showSimpleFilters || collapsedFilterCount > 0) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (hasAnyFilter) {
                            TextButton(
                                onClick = {
                                    selectedFamilyFilter = "ALL"
                                    selectedBrandFilter = "All Brands"
                                    selectedCapacityFilter = "ALL"
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(if (isUrdu) "ری سیٹ" else "Reset", fontSize = 11.5.sp, color = EmeraldPrimary)
                            }
                        }
                    }
                    if (showSimpleFilters) {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                // Category & Capacity Filter Chip Rows (hidden in Simple View until expanded)
                if (showExpandedIcControls) {
                // Category Filter Chips (LazyRow for instant tab open)
                val familyTabs = remember(isUrdu) {
                    listOf(
                        "ALL" to (if (isUrdu) "تمام آئی سی" else "All ICs"),
                        "UFS" to "UFS 3.1 / 4.0",
                        "eMCP" to "eMCP / uMCP",
                        "EMMC" to "eMMC 5.1",
                        "RAM" to "LPDDR5 / RAM",
                        "CPU" to (if (isUrdu) "سی پی یو SoC" else "CPU / SoC"),
                        "PMIC_RF" to (if (isUrdu) "پاور و نیٹ ورک" else "PMIC / RF"),
                        "LAPTOP" to (if (isUrdu) "لیپ ٹاپ NVMe" else "Laptop SSD")
                    )
                }
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(familyTabs, key = { it.first }) { (key, label) ->
                        val isSelected = selectedFamilyFilter == key
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedFamilyFilter = key }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Storage Capacity Quick Filter Pills
                val capacityTiers = remember(isUrdu) {
                    listOf(
                        "ALL" to (if (isUrdu) "تمام سائز" else "All Sizes"),
                        "16GB" to "16 GB",
                        "32GB" to "32 GB",
                        "64GB" to "64 GB",
                        "128GB" to "128 GB",
                        "256GB" to "256 GB",
                        "512GB+" to "512 GB+"
                    )
                }
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(capacityTiers, key = { it.first }) { (capKey, capLabel) ->
                        val isCapSelected = selectedCapacityFilter == capKey
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCapSelected) Color(0xFF0284C7) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(
                                1.dp,
                                if (isCapSelected) Color(0xFF0284C7) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectedCapacityFilter = capKey }
                                .testTag("ic_capacity_pill_${capKey.lowercase().replace("+", "_plus")}")
                        ) {
                            Text(
                                text = capLabel,
                                fontSize = 10.5.sp,
                                fontWeight = if (isCapSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isCapSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                }

                if (isAdminMode) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isWhatsAppBubbleRunning) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.40f)
                        ),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { WhatsAppScanPermissionActivity.launchOrStop(context) }
                            .testTag("whatsapp_bubble_scan_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        if (isWhatsAppBubbleRunning) {
                                            listOf(
                                                EmeraldPrimary.copy(alpha = 0.22f),
                                                EmeraldPrimary.copy(alpha = 0.08f)
                                            )
                                        } else {
                                            listOf(
                                                Color(0xFF059669).copy(alpha = 0.14f),
                                                Color(0xFF0284C7).copy(alpha = 0.06f)
                                            )
                                        }
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isWhatsAppBubbleRunning) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(EmeraldPrimary)
                                        )
                                    }
                                    Text(
                                        text = if (isWhatsAppBubbleRunning) {
                                            if (isUrdu) "واٹس ایپ فلوٹنگ ببل آن ہے" else "WhatsApp Floating Bubble Active"
                                        } else {
                                            if (isUrdu) "🫧 واٹس ایپ فلوٹنگ GB ببل شروع کریں" else "🫧 Start WhatsApp Floating GB Bubble"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isWhatsAppBubbleRunning) EmeraldPrimary else Color(0xFF047857),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = if (isWhatsAppBubbleRunning) {
                                        if (isUrdu) "واٹس ایپ میں تصویر کھول کر 🔍 GB Scan دبائیں • بند کرنے کے لیے ٹیپ کریں"
                                        else "Open WhatsApp board photo & tap 🔍 GB Scan • Tap here to stop"
                                    } else {
                                        if (isUrdu) "واٹس ایپ چھوڑے بغیر تصویر دیکھ کر فوراً GB اور ریٹ معلوم کریں (آف لائن)"
                                        else "Detect board GB & rate directly over WhatsApp without leaving chat (Offline)"
                                    },
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (isWhatsAppBubbleRunning) Color(0xFFDC2626) else EmeraldPrimary,
                                shadowElevation = 1.dp
                            ) {
                                Text(
                                    text = if (isWhatsAppBubbleRunning) {
                                        if (isUrdu) "بند کریں" else "STOP"
                                    } else {
                                        if (isUrdu) "آن کریں" else "START"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Admin-Only: 100% Free, Zero-API Earbud Voice GB Launcher
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, WhatsAppBubbleCyan.copy(alpha = 0.42f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showEarbudVoiceDialog = true }
                            .testTag("open_earbud_voice_gb_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            WhatsAppBubbleCyan.copy(alpha = 0.14f),
                                            EmeraldPrimary.copy(alpha = 0.06f)
                                        )
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Headset,
                                    contentDescription = "Earbud Voice GB",
                                    tint = WhatsAppBubbleCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isUrdu) "🎧 ایئربڈ وائس GB — کوڈ بولیں، GB سنیں"
                                        else "🎧 Earbud Voice GB — Speak Code, Hear GB",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = WhatsAppBubbleCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isUrdu) "مفت و آف لائن • شروع کے 3–5 حروف بولیں (کوئی API یا بلنگ نہیں)"
                                        else "100% Free Offline • Speak first 3–5 chars (Zero API/Billing)",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = WhatsAppBubbleCyan
                            ) {
                                Text(
                                    text = if (isUrdu) "مائیک" else "VOICE",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 2. RESULTS SUMMARY, BATCH LIST VALUATOR & SORT BAR
        // =========================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUrdu) "${filteredChips.size}/${dbStats.totalChips} آئی سی • ${dbStats.manufacturerCount} برانڈز"
                       else "${filteredChips.size}/${dbStats.totalChips} ICs • ${dbStats.manufacturerCount} Brands",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 6.dp)
                    .testTag("ic_database_stats_text")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isAdminMode) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = WhatsAppBubbleCyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, WhatsAppBubbleCyan.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showOcrShardDialog = true }
                            .testTag("open_ocr_shard_manager_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = "OCR Fixes & Shards",
                                tint = WhatsAppBubbleCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUrdu) "OCR/JSON" else "OCR/DB",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = WhatsAppBubbleCyan,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = EmeraldPrimary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showBatchValuatorDialog = true }
                            .testTag("open_batch_ic_valuator_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlaylistAddCheck,
                                contentDescription = "Batch IC List",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isUrdu) "بیچ لسٹ" else "Batch",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            selectedSortOrder = if (selectedSortOrder == IcDecoderEngine.IcSortOrder.NEWEST_FIRST) {
                                IcDecoderEngine.IcSortOrder.OLDEST_FIRST
                            } else {
                                IcDecoderEngine.IcSortOrder.NEWEST_FIRST
                            }
                        }
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = if (selectedSortOrder == IcDecoderEngine.IcSortOrder.NEWEST_FIRST)
                            (if (isUrdu) "نئی پہلے" else "Newest")
                        else
                            (if (isUrdu) "پرانی پہلے" else "Oldest"),
                        fontSize = 10.5.sp,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // =========================================================================
        // 3. BACKGROUND ONLINE SEARCH STATUS STRIP (When running or completed for another code)
        // =========================================================================
        val bgState = onlineSearchState
        val showFloatingBgBanner = when (bgState) {
            is OnlineIcSearchState.Searching -> bgState.query != normalizedQuery || query.trim().length < 3
            is OnlineIcSearchState.Found -> bgState.query != normalizedQuery && !bgState.chip.partNumber.equals(normalizedQuery, ignoreCase = true)
            else -> false
        }
        AnimatedVisibility(
            visible = showFloatingBgBanner,
            enter = FastMotion.fastFadeSlideIn(offsetDivisor = 4, fromTop = true),
            exit = FastMotion.fastFadeSlideOut(offsetDivisor = 4, toTop = true)
        ) {
            when (bgState) {
                is OnlineIcSearchState.Searching -> {
                    Surface(
                        color = Color(0xFF0284C7).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .testTag("background_online_searching_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF0284C7)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isUrdu) "بیک گراؤنڈ میں ${bgState.query} کی آن لائن تلاش جاری ہے..."
                                else "Searching ${bgState.query} online in background...",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                is OnlineIcSearchState.Found -> {
                    Surface(
                        color = EmeraldPrimary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .testTag("background_online_found_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isUrdu) "✓ ${bgState.chip.partNumber} (${IcDecoderEngine.getDisplayCapacityLabel(bgState.chip)}) ڈیٹا بیس میں شامل ہو گیا"
                                else "✓ ${bgState.chip.partNumber} (${IcDecoderEngine.getDisplayCapacityLabel(bgState.chip)}) added to DB",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { viewModel.viewOnlineFoundChip(bgState.chip) }
                            ) {
                                Text(if (isUrdu) "دیکھیں" else "View", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
                else -> {}
            }
        }

        // =========================================================================
        // 3b. COMPACT DECODED RESULT BANNER (If user searched a specific custom code)
        // =========================================================================
        val isUnverified = IcDecoderEngine.isUnverifiedChip(liveDecoded)
        if (query.trim().length >= 3 && liveDecoded.partNumber.isNotBlank()) {
            val decodedCapLabel = IcDecoderEngine.getDisplayCapacityLabel(liveDecoded)
            val cardAccent = if (isUnverified) Color(0xFFD97706) else EmeraldPrimary
            val cardContainer = if (isUnverified) Color(0xFFF59E0B).copy(alpha = 0.11f) else EmeraldPrimary.copy(alpha = 0.10f)
            val isSearchingThis = onlineSearchState is OnlineIcSearchState.Searching &&
                (onlineSearchState as OnlineIcSearchState.Searching).query == normalizedQuery
            val foundThis = onlineSearchState as? OnlineIcSearchState.Found
            val showFoundBadge = !isUnverified && foundThis != null &&
                (foundThis.query == normalizedQuery || foundThis.chip.partNumber.equals(liveDecoded.partNumber, ignoreCase = true))
            val notFoundThis = (onlineSearchState as? OnlineIcSearchState.NotFound)?.takeIf { it.query == normalizedQuery }
            val errorThis = (onlineSearchState as? OnlineIcSearchState.Error)?.takeIf { it.query == normalizedQuery }

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = cardContainer),
                border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.50f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clickable { detailedChipToShow = liveDecoded }
                    .testTag("decoded_ic_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = liveDecoded.partNumber,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = cardAccent
                                ) {
                                    Text(
                                        text = if (isUnverified) "Unverified" else decodedCapLabel,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            val extraRamHint = if (!liveDecoded.romCapacity.startsWith("N/A", ignoreCase = true) &&
                                liveDecoded.ramCapacity.isNotBlank() &&
                                liveDecoded.ramCapacity != "N/A"
                            ) " • ${liveDecoded.ramCapacity}" else if (liveDecoded.romCapacity.startsWith("N/A", ignoreCase = true)) {
                                " • Discrete RAM (No ROM)"
                            } else ""
                            Text(
                                text = "${liveDecoded.manufacturer} • ${liveDecoded.chipType}$extraRamHint",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val isDiscreteRam = IcDecoderEngine.isDiscreteRamChip(liveDecoded)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (showIcSearchRates) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = if (isDiscreteRam || isUnverified) "Rs. 0" else "Rs. ${"%,.0f".format(liveDecoded.scrapValuePkr)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isDiscreteRam || isUnverified) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldPrimary
                                    )
                                    Text(
                                        text = if (isUnverified) "Verify / Search" else if (isDiscreteRam) "RAM Only (Storage Rate)" else "/ chip",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (!isUnverified) {
                                // Voice announcement
                                IconButton(
                                    onClick = { VoiceAnnouncer.speakDecodedIc(context, liveDecoded, isUrdu, includeRate = showIcSearchRates) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("speak_decoded_ic_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldPrimary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "Announce IC Rate",
                                            tint = EmeraldPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // Add to lot
                                IconButton(
                                    onClick = {
                                        viewModel.addDecodedIcToLot(liveDecoded, 1.0)
                                        onNavigateToCalculator()
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("add_ic_to_calc_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddShoppingCart,
                                            contentDescription = "Add to Lot",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                // WhatsApp
                                IconButton(
                                    onClick = {
                                        val capText = IcDecoderEngine.getDisplayCapacityLabel(liveDecoded)
                                        val valuePart = if (showIcSearchRates) " Valued at Rs. ${liveDecoded.scrapValuePkr.toInt()} each." else ""
                                        val msg = "Salam Ali Malik bhai,\n\nI have IC chips to sell: *${liveDecoded.partNumber}* (${liveDecoded.manufacturer} $capText ${liveDecoded.chipType} ${liveDecoded.bgaPackage}).$valuePart Please quote your purchase rate."
                                        viewModel.contactAliMalikWhatsApp(context, msg)
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sell_ic_to_malik_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF059669)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Chat,
                                            contentDescription = "Sell to Malik",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // #2/#3/#4 Confidence Tier, Date-Code, Suffix & Auto-Cleaned Hint
                    if (liveReport != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        IcConfidenceAndMetaRow(
                            report = liveReport,
                            isUrdu = isUrdu
                        )

                        // Quick Compare & Cross-Ref Button Row
                        if (!isUnverified) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { compareBaseChip = liveDecoded },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("compare_ic_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                                        contentDescription = "Compare Chips",
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isUrdu) "موازنہ / متبادل (${liveReport.crossReferences.size})"
                                        else "Compare / Equiv (${liveReport.crossReferences.size})",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (isAdminMode && !liveReport.isSelfLearned && normalizedQuery != liveDecoded.partNumber.uppercase(Locale.ROOT)) {
                                    OutlinedButton(
                                        onClick = {
                                            IcOcrCorrectionStore.saveCorrection(context, normalizedQuery, liveDecoded.partNumber)
                                            android.widget.Toast.makeText(
                                                context,
                                                "Saved OCR fix: $normalizedQuery → ${liveDecoded.partNumber}",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("quick_save_ocr_fix_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoFixHigh,
                                            contentDescription = "Teach OCR Fix",
                                            tint = WhatsAppBubbleCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isUrdu) "OCR محفوظ" else "Save Fix",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = WhatsAppBubbleCyan
                                        )
                                    }
                                }
                            }
                        }

                        // #6 Safety / Fake / RAM-Only / Mismatch Alerts
                        if (liveReport.safetyAlerts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            IcSafetyAlertsBanner(
                                alerts = liveReport.safetyAlerts,
                                isUrdu = isUrdu
                            )
                        }

                        // #5 Top-N Ranked Candidate Suggestions ("Did you mean?")
                        if (liveReport.candidates.size > 1) {
                            Spacer(modifier = Modifier.height(6.dp))
                            IcTopCandidatesStrip(
                                rawQuery = normalizedQuery,
                                candidates = liveReport.candidates,
                                primaryPartNumber = liveDecoded.partNumber,
                                isAdminMode = isAdminMode,
                                isUrdu = isUrdu,
                                showRates = showIcSearchRates,
                                onSelectCandidate = { cand ->
                                    viewModel.performIcSearch(cand.chip.partNumber)
                                },
                                onSaveOcrFix = { misread, canonical ->
                                    IcOcrCorrectionStore.saveCorrection(context, misread, canonical)
                                    viewModel.performIcSearch(canonical)
                                    android.widget.Toast.makeText(
                                        context,
                                        "Learned: $misread → $canonical",
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                            )
                        }
                    }

                    // Actionable Online Search Row when IC is Unverified
                    if (isUnverified) {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (isSearchingThis) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0284C7).copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF0284C7)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isUrdu) "بیک گراؤنڈ میں آن لائن تلاش جاری ہے... (پہلے مقامی طور پر محفوظ ہو گا)"
                                    else "Searching online datasheet (saves locally first)...",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            if (errorThis != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = errorThis.message,
                                        fontSize = 11.sp,
                                        color = Color(0xFFDC2626),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else if (notFoundThis != null) {
                                Text(
                                    text = if (isUrdu) "آن لائن بھی اس کوڈ کی تصدیق نہ ہو سکی۔ براہِ کرم مکمل پارٹ نمبر چیک کریں۔"
                                    else "Not found in online datasheets either. Verify the exact etched laser code.",
                                    fontSize = 11.sp,
                                    color = Color(0xFFB45309),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            } else {
                                Text(
                                    text = if (isUrdu) "یہ آئی سی ڈیٹا بیس میں موجود نہیں — آن لائن سرچ کریں اور آئندہ کے لیے محفوظ کریں۔"
                                    else "Not in local database yet — search online to decode & save for next time.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }

                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    viewModel.searchUnknownIcOnline(context, query)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0284C7),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("search_online_ic_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cloud,
                                    contentDescription = "Search Online",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        errorThis != null || notFoundThis != null ->
                                            if (isUrdu) "دوبارہ آن لائن سرچ کریں" else "Retry Search Online"
                                        else ->
                                            if (isUrdu) "آن لائن سرچ کریں (ڈیٹا بیس میں محفوظ)" else "Search Online & Save to DB"
                                    },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (showFoundBadge || (isAdminMode && liveDecoded.isCloudResult)) {
                        val partUpper = liveDecoded.partNumber.trim().uppercase(Locale.ROOT)
                        val isSyncedToCloud = (foundThis?.syncedToCloud == true) || (partUpper in cloudSavedChipCodes)
                        val isSavingThis = cloudSavingChipCode == partUpper

                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = EmeraldPrimary.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSyncedToCloud) Icons.Default.CloudDone else Icons.Default.Check,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isSyncedToCloud && isUrdu -> "✓ مشترکہ کلاؤڈ DB میں تصدیق شدہ و محفوظ"
                                        isSyncedToCloud -> "✓ Verified & Saved in Shared Cloud IC DB"
                                        isUrdu -> "آن لائن تلاش مکمل — مقامی طور پر محفوظ (کلاؤڈ تصدیق باقی)"
                                        else -> "Found via ${foundThis?.sourceLabel ?: "Online AI"} • Saved Locally Only"
                                    },
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = EmeraldPrimary
                                )
                            }
                        }

                        if (isAdminMode && liveDecoded.isCloudResult && !isSyncedToCloud) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { viewModel.confirmSaveIcToCloud(context, liveDecoded) },
                                enabled = !isSavingThis,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0284C7),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("confirm_save_ic_cloud_button")
                            ) {
                                if (isSavingThis) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.CloudUpload,
                                        contentDescription = "Confirm and Save to Cloud",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isUrdu) "☁️ تصدیق کریں اور کلاؤڈ DB میں محفوظ کریں"
                                    else "☁️ Confirm & Save to Cloud DB",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // 4. FAST IC LIST (Multiple ICs visible per screen)
        // =========================================================================
        if (filteredChips.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isUrdu) "کوئی آئی سی نہیں ملا۔ اوپر سرچ باکس میں پارٹ نمبر لکھیں یا آن لائن سرچ کریں۔"
                               else "No matching IC found locally. Tap Search Online below to check & add to DB.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                    if (normalizedQuery.length >= 3 && isUnverified) {
                        Spacer(modifier = Modifier.height(12.dp))
                        val isSearchingEmpty = onlineSearchState is OnlineIcSearchState.Searching &&
                            (onlineSearchState as OnlineIcSearchState.Searching).query == normalizedQuery
                        if (isSearchingEmpty) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = Color(0xFF0284C7)
                            )
                        } else {
                            Button(
                                onClick = {
                                    keyboardController?.hide()
                                    viewModel.searchUnknownIcOnline(context, query)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0284C7),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("empty_search_online_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Cloud,
                                    contentDescription = "Search Online",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isUrdu) "آن لائن سرچ کریں (${normalizedQuery})" else "Search Online ($normalizedQuery)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = filteredChips,
                    key = { it.partNumber },
                    contentType = { "ic_row" }
                ) { chip ->
                    CompactIcRowItem(
                        chip = chip,
                        isUrdu = isUrdu,
                        showRates = showIcSearchRates,
                        onClick = { detailedChipToShow = chip },
                        onAddToLot = {
                            viewModel.addDecodedIcToLot(chip, 1.0)
                            onNavigateToCalculator()
                        },
                        onWhatsApp = {
                            val capText = IcDecoderEngine.getDisplayCapacityLabel(chip)
                            val valuePart = if (showIcSearchRates) " Valued at Rs. ${chip.scrapValuePkr.toInt()} each." else ""
                            val msg = "Salam Ali Malik bhai,\n\nI have IC chips to sell: *${chip.partNumber}* (${chip.manufacturer} $capText ${chip.chipType} ${chip.bgaPackage}).$valuePart Please quote rate."
                            viewModel.contactAliMalikWhatsApp(context, msg)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }

    // =========================================================================
    // 5. DETAILED SPECS MODAL DIALOG (Opens ONLY on tap, keeping main screen simple!)
    // =========================================================================
    detailedChipToShow?.let { chip ->
        AlertDialog(
            onDismissRequest = { detailedChipToShow = null },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chip.partNumber,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${chip.manufacturer} • ${chip.chipType}",
                            fontSize = 11.sp,
                            color = EmeraldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { VoiceAnnouncer.speakDecodedIc(context, chip, isUrdu, includeRate = showIcSearchRates) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Announce IC",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (showIcSearchRates) {
                            Spacer(modifier = Modifier.width(4.dp))
                            val isDetailRam = IcDecoderEngine.isDiscreteRamChip(chip)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isDetailRam) "Rs. 0" else "Rs. ${chip.scrapValuePkr.toInt()}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isDetailRam) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldPrimary
                                )
                                if (isDetailRam) {
                                    Text(
                                        text = "RAM Only · Storage Rate",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Storage Capacity:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(chip.romCapacity, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("RAM / Bus Config:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(chip.ramCapacity, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("BGA Package / Pins:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(chip.bgaPackage, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Mandi Rate Tier:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(chip.scrapGrade, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (showIcSearchRates) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Wholesale Lot Range:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(chip.scrapRangePkr, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        }
                    }

                    if (chip.typicalPhones.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Typical Motherboards:", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(chip.typicalPhones, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = {
                            val selected = chip
                            detailedChipToShow = null
                            compareBaseChip = selected
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("dialog_compare_ic_btn")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUrdu) "دوسری چپ سے موازنہ / متبادل دیکھیں" else "Compare / Find Equivalent Chips",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val detailUpper = chip.partNumber.trim().uppercase(Locale.ROOT)
                    val detailSynced = detailUpper in cloudSavedChipCodes
                    val detailSaving = cloudSavingChipCode == detailUpper
                    if (isAdminMode && chip.isCloudResult && !detailSynced) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { viewModel.confirmSaveIcToCloud(context, chip) },
                            enabled = !detailSaving,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0284C7),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("dialog_confirm_save_ic_cloud_button")
                        ) {
                            Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "☁️ تصدیق کریں اور کلاؤڈ DB میں محفوظ کریں" else "☁️ Confirm & Save to Cloud DB",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val capText = IcDecoderEngine.getDisplayCapacityLabel(chip)
                        val valuePart = if (showIcSearchRates) " Valued at Rs. ${chip.scrapValuePkr.toInt()} each." else ""
                        val msg = "Salam Ali Malik bhai,\n\nI have IC chips to sell: *${chip.partNumber}* (${chip.manufacturer} $capText ${chip.chipType} ${chip.bgaPackage}).$valuePart Please quote rate."
                        viewModel.contactAliMalikWhatsApp(context, msg)
                        detailedChipToShow = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp Deal", fontSize = 12.sp)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        viewModel.addDecodedIcToLot(chip, 1.0)
                        detailedChipToShow = null
                        onNavigateToCalculator()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("+ Add to Lot", fontSize = 12.sp)
                }
            }
        )
    }

    // Optical CameraX Scanner Dialog
    if (showScannerDialog) {
        CameraChipScannerDialog(
            onDismiss = { showScannerDialog = false },
            onChipScanned = { chipCode ->
                viewModel.performIcSearch(chipCode)
                showScannerDialog = false
            },
            isUrdu = isUrdu,
            showRates = showIcSearchRates,
            onMultiChipsAddToLot = { storageChips ->
                viewModel.addMultiChipsToLot(storageChips)
                showScannerDialog = false
                onNavigateToCalculator()
            },
            onSendBoardWhatsApp = { msg ->
                viewModel.contactAliMalikWhatsApp(context, msg)
            },
            onSearchOnline = { code ->
                viewModel.onIcQueryChanged(code)
                viewModel.searchUnknownIcOnline(context, code)
                showScannerDialog = false
            }
        )
    }

    if (showBatchValuatorDialog && isAdminMode) {
        BatchIcValuationDialog(
            isUrdu = isUrdu,
            onDismiss = { showBatchValuatorDialog = false },
            onAddVerifiedToLot = { entries ->
                entries.forEach { entry ->
                    viewModel.addDecodedIcToLot(entry.decodedChip, entry.quantity.toDouble())
                }
                showBatchValuatorDialog = false
                onNavigateToCalculator()
            },
            onShareWhatsApp = { msg ->
                viewModel.contactAliMalikWhatsApp(context, msg)
                showBatchValuatorDialog = false
            }
        )
    }

    if (showEarbudVoiceDialog && isAdminMode) {
        EarbudVoiceGbDialog(
            icCatalog = allCachedChips,
            isUrdu = isUrdu,
            onDismiss = { showEarbudVoiceDialog = false },
            onSelectDecodedCode = { code ->
                viewModel.performIcSearch(code)
            },
            onAddToBill = { chip ->
                viewModel.addDecodedIcToLot(chip, 1.0)
                onNavigateToCalculator()
            }
        )
    }

    compareBaseChip?.let { base ->
        val crossRefs = remember(base, allCachedChips) {
            IcDecoderIntelligence.findCrossReferences(base, allCachedChips, limit = 6)
        }
        IcCompareAndCrossRefDialog(
            baseChip = base,
            crossRefs = crossRefs,
            allChips = allCachedChips,
            isUrdu = isUrdu,
            showRates = showIcSearchRates,
            onDismiss = { compareBaseChip = null },
            onSelectChipForLookup = { code -> viewModel.performIcSearch(code) }
        )
    }

    if (showOcrShardDialog && isAdminMode) {
        IcAdminOcrAndShardDialog(
            initialMisread = normalizedQuery,
            isUrdu = isUrdu,
            onDismiss = { showOcrShardDialog = false },
            onCatalogChanged = { IcDecoderEngine.notifyCatalogUpdated() }
        )
    }
}

/**
 * Super clean, high-density compact IC Card showing only actionable data:
 * - Part number
 * - Brand & Type
 * - Storage & BGA Badge
 * - Scrap Buying Price (PKR)
 * - Quick Action Buttons (+ Lot, WhatsApp)
 */
@Composable
private fun CompactIcRowItem(
    chip: DecodedIcChip,
    isUrdu: Boolean,
    showRates: Boolean = true,
    onClick: () -> Unit,
    onAddToLot: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val isDiscreteRam = IcDecoderEngine.isDiscreteRamChip(chip)
    val isUfsChip = !isDiscreteRam && chip.chipType.contains("UFS", ignoreCase = true)
    val capBadgeBg = when {
        isDiscreteRam -> MaterialTheme.colorScheme.surfaceVariant
        isUfsChip -> WhatsAppBubbleCyan.copy(alpha = 0.14f)
        else -> EmeraldPrimary.copy(alpha = 0.14f)
    }
    val capBadgeFg = when {
        isDiscreteRam -> MaterialTheme.colorScheme.onSurfaceVariant
        isUfsChip -> WhatsAppBubbleCyan
        else -> EmeraldPrimary
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isUfsChip) WhatsAppBubbleCyan.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Model, Brand, Storage Pill & BGA
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = chip.partNumber,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Color-coded Capacity Pill (Cyan for UFS, Emerald for eMCP/eMMC, Slate for RAM)
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = capBadgeBg
                    ) {
                        Text(
                            text = IcDecoderEngine.getDisplayCapacityLabel(chip),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = capBadgeFg,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                        )
                    }

                    // Package Tag
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                    ) {
                        Text(
                            text = chip.bgaPackage,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${chip.manufacturer} • ${chip.chipType}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right Column: Price and Action Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (showRates) {
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(end = 2.dp)) {
                        Text(
                            text = if (isDiscreteRam) "Rs. 0" else "Rs. ${"%,.0f".format(chip.scrapValuePkr)}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isDiscreteRam) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldPrimary
                        )
                        Text(
                            text = if (isDiscreteRam) "RAM (No Extra)" else "/ chip",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Add to lot button
                IconButton(
                    onClick = onAddToLot,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddShoppingCart,
                            contentDescription = "Add to Lot",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // WhatsApp deal button
                IconButton(
                    onClick = onWhatsApp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF059669)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = "WhatsApp",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
