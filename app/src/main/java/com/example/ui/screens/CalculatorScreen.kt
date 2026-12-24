package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import com.example.ui.theme.FastMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.components.BoardLotGraderDialog
import com.example.ui.components.CameraChipScannerDialog
import com.example.ui.components.DailyMandiSummaryDialog
import com.example.ui.components.EditLotItemDialog
import com.example.ui.components.KhataBakayaSummaryBanner
import com.example.ui.components.PreciousMetalsCalculator
import com.example.ui.components.QuickBillSearchCard
import com.example.ui.components.SavedQuotesPanel
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.NotificationsActive
import com.example.ui.components.LotPhotoProofDialog
import com.example.ui.components.OverdueUdhaarReminderDialog
import com.example.ui.components.ThermalReceiptDialog
import com.example.ui.components.VoiceToBillDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Customer
import com.example.data.model.CustomerItemRateRecord
import com.example.data.model.CustomerLoyaltyEngine
import com.example.data.model.LoyaltyTier
import com.example.data.model.PosInvoice
import com.example.data.model.ScrapLotItem
import com.example.data.model.ScrapRateItem
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassCardBg
import com.example.ui.theme.GlassCardBorder
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonMint
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RateDownRed
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.InvoicePdfPrinter
import com.example.util.VoiceAnnouncer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun CalculatorScreen(
    viewModel: ScrapViewModel,
    onNavigateToRates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val lotItems by viewModel.lotItems.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val posInvoices by viewModel.posInvoices.collectAsState()
    val savedQuotes by viewModel.savedQuotes.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val simpleCustomerMode by viewModel.simpleCustomerMode.collectAsStateWithLifecycle()
    val isSimpleView = !isAdminMode && simpleCustomerMode
    val isUrdu by viewModel.isUrdu.collectAsState()
    val textScaleFactor by viewModel.textScaleFactor.collectAsState()
    val displayScaleFactor by viewModel.displayScaleFactor.collectAsState()
    val isPosFocusMode by viewModel.isPosFocusMode.collectAsState()
    val allRatesState by viewModel.allRates.collectAsState()
    val customerLastRates by viewModel.customerLastRates.collectAsState()
    val autoApplyCustomerLastRate by viewModel.autoApplyCustomerLastRate.collectAsState()
    val learnedChipsRevision by viewModel.learnedChipsRevision.collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }

    var showAddDialog by remember { mutableStateOf(false) }
    var prefillAddItemName by remember { mutableStateOf("") }
    var showSaveQuoteDialog by remember { mutableStateOf(false) }
    var showCustomerManager by remember { mutableStateOf(false) }
    var showRecentInvoices by remember { mutableStateOf(false) }
    var showDailyMandiSummary by remember { mutableStateOf(false) }
    var showGraderDialog by remember { mutableStateOf(false) }
    var showVoiceBillDialog by remember { mutableStateOf(false) }
    var showIcScannerDialog by remember { mutableStateOf(false) }
    var showMorePosToolsInFocus by remember { mutableStateOf(false) }
    var showDisplayAndFontStrip by remember { mutableStateOf(false) }
    var activeInvoiceForReceipt by remember { mutableStateOf<PosInvoice?>(null) }
    var activeThermalInvoice by remember { mutableStateOf<PosInvoice?>(null) }
    var activeCustomerForWasooli by remember { mutableStateOf<Customer?>(null) }
    var editingLotItem by remember { mutableStateOf<ScrapLotItem?>(null) }
    var invoiceIdForPhotoProof by remember { mutableStateOf<String?>(null) }
    var showOverdueRemindersDialog by remember { mutableStateOf(false) }
    var quickSearchQuery by remember { mutableStateOf("") }
    var posSubTab by remember { mutableStateOf(0) } // 0: Scrap POS, 1: Gold & Metal Yield, 2: Saved Quotes

    var transactionType by remember { mutableStateOf("Purchase (خریداری)") }
    var paymentMode by remember { mutableStateOf("Cash (نقد)") }
    var amountPaidInput by remember { mutableStateOf("") }
    var hasCustomPaidAmount by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadCustomers(context)
    }

    val liveMandiRates = remember(selectedCity, allRatesState) {
        ScrapRepository.getRatesForCity(selectedCity)
    }
    val allIcCatalog = remember(allRatesState, learnedChipsRevision) {
        IcDecoderEngine.getFilteredChips(sortOrder = IcDecoderEngine.IcSortOrder.NEWEST_FIRST)
    }
    val rememberedItemsForCustomer = remember(selectedCustomer, customerLastRates, posInvoices, isAdminMode) {
        if (isAdminMode) viewModel.getCustomerRememberedItems(selectedCustomer) else emptyList()
    }
    val differingCustomerLastRatesCount = remember(lotItems, selectedCustomer, customerLastRates, posInvoices, isAdminMode) {
        if (!isAdminMode || selectedCustomer == null) 0
        else lotItems.count { item ->
            val rec = viewModel.getCustomerLastRateForItem(selectedCustomer, item.name)
            rec != null && kotlin.math.abs(rec.lastRatePkr - item.unitPricePkr) > 0.01
        }
    }

    val netPayable = viewModel.totalNetPkr
    val rawPaid = amountPaidInput.toDoubleOrNull()
    val amountPaidValue = when {
        hasCustomPaidAmount && rawPaid != null && rawPaid.isFinite() && rawPaid >= 0.0 ->
            rawPaid.coerceAtMost(1_000_000_000.0)
        hasCustomPaidAmount && amountPaidInput.isBlank() -> 0.0
        paymentMode.startsWith("Udhaar") -> 0.0
        else -> netPayable
    }
    val balanceDueValue = (netPayable - amountPaidValue).coerceAtLeast(0.0)
    val overpaymentValue = (amountPaidValue - netPayable).coerceAtLeast(0.0)
    val prevCustomerUdhaar = if (isAdminMode) (selectedCustomer?.balanceDuePkr ?: 0.0).coerceAtLeast(0.0) else 0.0
    val projectedTotalKhata = if (isAdminMode && selectedCustomer != null) {
        (prevCustomerUdhaar + balanceDueValue - overpaymentValue).coerceAtLeast(0.0)
    } else {
        balanceDueValue
    }
    val effectivePaymentStatus = when {
        balanceDueValue > 0.0 && amountPaidValue > 0.0 -> "Partial + Udhaar (نقد + ادھار)"
        balanceDueValue > 0.0 -> "Udhaar (ادھار)"
        else -> paymentMode
    }

    val animatedNetPayable by animateIntAsState(
        targetValue = netPayable.toInt(),
        animationSpec = FastMotion.easeOutEnter(150),
        label = "pos_net_payable"
    )
    val animatedGross by animateIntAsState(
        targetValue = viewModel.totalGrossPkr.toInt(),
        animationSpec = FastMotion.easeOutEnter(150),
        label = "pos_gross"
    )
    val animatedDeductions by animateIntAsState(
        targetValue = viewModel.totalDeductionPkr.toInt(),
        animationSpec = FastMotion.easeOutEnter(150),
        label = "pos_deductions"
    )

    LaunchedEffect(isPosFocusMode) {
        if (isPosFocusMode && posSubTab != 0) {
            posSubTab = 0
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Slim Sticky POS Bar (Designed so keyboard never hides billing items or search)
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassCardBg),
            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassCardBorder, RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Sub-tabs & Summary/History Row (hidden in Focus POS mode and Simple Customer View for clean workspace)
                if (!isPosFocusMode && !isSimpleView) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val posTabSelected = posSubTab == 0
                            Surface(
                                color = if (posTabSelected) NeonMint.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.04f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (posTabSelected) NeonMint else PureWhite.copy(alpha = 0.1f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { posSubTab = 0 }
                            ) {
                                Text(
                                    text = if (isAdminMode) {
                                        if (isUrdu) "🧾 بلنگ POS" else "🧾 Scrap POS"
                                    } else {
                                        if (isUrdu) "🧾 لاٹ حساب" else "🧾 Lot Hisab"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = if (posTabSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (posTabSelected) NeonMint else PureWhite.copy(alpha = 0.72f),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    maxLines = 1
                                )
                            }

                            val goldTabSelected = posSubTab == 1
                            Surface(
                                color = if (goldTabSelected) GoldAccent.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.04f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (goldTabSelected) GoldAccent else PureWhite.copy(alpha = 0.1f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { posSubTab = 1 }
                            ) {
                                Text(
                                    text = "⚖️ Gold Yield",
                                    fontSize = 11.sp,
                                    fontWeight = if (goldTabSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (goldTabSelected) GoldAccent else PureWhite.copy(alpha = 0.72f),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    maxLines = 1
                                )
                            }

                            val quotesTabSelected = posSubTab == 2
                            Surface(
                                color = if (quotesTabSelected) CyberCyan.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.04f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (quotesTabSelected) CyberCyan else PureWhite.copy(alpha = 0.1f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { posSubTab = 2 }
                                    .testTag("calc_quotes_subtab")
                            ) {
                                Text(
                                    text = "📒 Quotes (${savedQuotes.size})",
                                    fontSize = 11.sp,
                                    fontWeight = if (quotesTabSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (quotesTabSelected) CyberCyan else PureWhite.copy(alpha = 0.72f),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    maxLines = 1
                                )
                            }
                        }

                        if (isAdminMode) {
                            Spacer(modifier = Modifier.width(4.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { showDailyMandiSummary = true },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(PureWhite.copy(alpha = 0.08f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Assessment,
                                            contentDescription = "Daily Mandi Summary",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { showRecentInvoices = true },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(PureWhite.copy(alpha = 0.08f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.History,
                                            contentDescription = "History",
                                            tint = PureWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (posSubTab == 0) {
                    // Row 1: Compact Customer Pill + Quick Font Size (A- / A+) + Focus POS Mode Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = PureWhite.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isAdminMode) CyberCyan.copy(alpha = 0.4f) else PureWhite.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (isAdminMode) showCustomerManager = true
                                    else viewModel.requestAdminAccess { showCustomerManager = true }
                                }
                                .testTag("customer_selector_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isAdminMode) Icons.Default.Person else Icons.Default.Lock,
                                    contentDescription = "Select Customer",
                                    tint = if (isAdminMode) CyberCyan else GoldAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isAdminMode) {
                                        selectedCustomer?.name ?: "Walk-in"
                                    } else {
                                        if (isUrdu) "نقد گاہک (کھاتہ لاک)" else "Walk-in (Khata 🔒)"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                val activeCust = selectedCustomer
                                if (isAdminMode && activeCust != null && activeCust.balanceDuePkr > 0) {
                                    Surface(
                                        color = RateDownRed.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(5.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(5.dp))
                                            .clickable { activeCustomerForWasooli = activeCust }
                                            .testTag("active_customer_wasooli_badge")
                                    ) {
                                        Text(
                                            text = "بقایا ${activeCust.balanceDuePkr.toInt()}",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RateDownRed,
                                            maxLines = 1,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isAdminMode) {
                            Surface(
                                color = RateDownRed.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, RateDownRed.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.lockAdminMode(context, credentialManager, coroutineScope)
                                        Toast.makeText(
                                            context,
                                            if (isUrdu) "کھاتہ فوری لاک ہو گیا!" else "Khata Quick-Locked",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    .testTag("pos_quick_lock_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Quick Lock Khata",
                                    tint = RateDownRed,
                                    modifier = Modifier.padding(8.dp).size(15.dp)
                                )
                            }
                        }

                        // Inline Quick Font & Display Size Control + Focus Toggle (hidden in Simple Customer View)
                        if (!isSimpleView) {
                        val displayPct = kotlin.math.round(displayScaleFactor * 100).toInt()
                        val fontPct = kotlin.math.round(textScaleFactor * 100).toInt()
                        Surface(
                            color = if (showDisplayAndFontStrip) CyberCyan.copy(alpha = 0.14f) else PureWhite.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (showDisplayAndFontStrip) CyberCyan.copy(alpha = 0.55f) else PureWhite.copy(alpha = 0.14f)
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "A-",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (textScaleFactor > 0.86f) PureWhite else PureWhite.copy(alpha = 0.35f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(enabled = textScaleFactor > 0.86f) {
                                            viewModel.decreaseTextSize(context)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 6.dp)
                                        .testTag("pos_font_decrease_btn")
                                )
                                Text(
                                    text = if (displayPct == 100) "${fontPct}%" else "${displayPct}/${fontPct}%",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(5.dp))
                                        .clickable { showDisplayAndFontStrip = !showDisplayAndFontStrip }
                                        .padding(horizontal = 4.dp, vertical = 6.dp)
                                        .testTag("pos_display_size_toggle")
                                )
                                Text(
                                    text = "A+",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (textScaleFactor < 1.54f) NeonMint else PureWhite.copy(alpha = 0.35f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(enabled = textScaleFactor < 1.54f) {
                                            viewModel.increaseTextSize(context)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 6.dp)
                                        .testTag("pos_font_increase_btn")
                                )
                            }
                        }

                        // Focus POS Mode Toggle (Clean full-space billing)
                        Surface(
                            color = if (isPosFocusMode) NeonMint.copy(alpha = 0.22f) else PureWhite.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isPosFocusMode) NeonMint else PureWhite.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.togglePosFocusMode(context) }
                                .testTag("pos_focus_mode_toggle")
                        ) {
                            Text(
                                text = if (isPosFocusMode) "✕ Focus" else "⚡ Focus",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPosFocusMode) NeonMint else GoldAccent,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 7.dp),
                                maxLines = 1
                            )
                        }
                        }
                    }

                    AnimatedVisibility(visible = showDisplayAndFontStrip && !isSimpleView) {
                        Surface(
                            color = PureWhite.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pos_display_font_strip")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isUrdu) "ڈسپلے زوم: ${kotlin.math.round(displayScaleFactor * 100).toInt()}%" else "Display Zoom: ${kotlin.math.round(displayScaleFactor * 100).toInt()}%",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = PureWhite.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable(enabled = displayScaleFactor > 0.81f) {
                                                    viewModel.decreaseDisplaySize(context)
                                                }
                                                .testTag("pos_display_decrease_btn")
                                        ) {
                                            Text(
                                                text = "🔍-",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (displayScaleFactor > 0.81f) PureWhite else PureWhite.copy(alpha = 0.35f),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                            )
                                        }
                                        listOf(0.85f, 1.00f, 1.15f).forEach { preset ->
                                            val active = kotlin.math.abs(displayScaleFactor - preset) < 0.03f
                                            Surface(
                                                color = if (active) CyberCyan.copy(alpha = 0.24f) else PureWhite.copy(alpha = 0.05f),
                                                shape = RoundedCornerShape(6.dp),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    if (active) CyberCyan else PureWhite.copy(alpha = 0.14f)
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { viewModel.setDisplayScaleFactor(preset, context) }
                                                    .testTag("pos_display_preset_${kotlin.math.round(preset * 100).toInt()}")
                                            ) {
                                                Text(
                                                    text = "${kotlin.math.round(preset * 100).toInt()}%",
                                                    fontSize = 10.sp,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (active) CyberCyan else PureWhite.copy(alpha = 0.82f),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = PureWhite.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable(enabled = displayScaleFactor < 1.29f) {
                                                    viewModel.increaseDisplaySize(context)
                                                }
                                                .testTag("pos_display_increase_btn")
                                        ) {
                                            Text(
                                                text = "🔍+",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (displayScaleFactor < 1.29f) NeonMint else PureWhite.copy(alpha = 0.35f),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isUrdu) "فونٹ سائز: ${kotlin.math.round(textScaleFactor * 100).toInt()}%" else "Font: ${kotlin.math.round(textScaleFactor * 100).toInt()}%",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonMint
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf(1.00f, 1.20f, 1.40f, 1.55f).forEach { preset ->
                                            val active = kotlin.math.abs(textScaleFactor - preset) < 0.03f
                                            Surface(
                                                color = if (active) NeonMint.copy(alpha = 0.22f) else PureWhite.copy(alpha = 0.05f),
                                                shape = RoundedCornerShape(6.dp),
                                                border = androidx.compose.foundation.BorderStroke(
                                                    1.dp,
                                                    if (active) NeonMint else PureWhite.copy(alpha = 0.14f)
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { viewModel.setTextScaleFactor(preset, context) }
                                            ) {
                                                Text(
                                                    text = "${kotlin.math.round(preset * 100).toInt()}%",
                                                    fontSize = 10.sp,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (active) NeonMint else PureWhite.copy(alpha = 0.82f),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            color = GoldAccent.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { viewModel.resetDisplayAndTextSize(context) }
                                                .testTag("pos_display_font_reset_btn")
                                        ) {
                                            Text(
                                                text = if (isUrdu) "ری سیٹ" else "Reset",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GoldAccent,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Row 2: Compact Net Payable + Custom Add + Primary POS Bill Button
                    Surface(
                        color = NeonMint.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonMint.copy(alpha = 0.32f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "Rs. $animatedNetPayable",
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                            color = NeonMint,
                                            maxLines = 1
                                        )
                                        if (lotItems.isNotEmpty()) {
                                            Surface(
                                                color = NeonMint.copy(alpha = 0.16f),
                                                shape = RoundedCornerShape(5.dp)
                                            ) {
                                                Text(
                                                    text = "${lotItems.size}",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = NeonMint,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                VoiceAnnouncer.speakLotTotal(context, lotItems.size, netPayable, isUrdu)
                                            },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(NeonMint.copy(alpha = 0.16f), CircleShape)
                                                .testTag("calc_voice_announce_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "Announce Lot Total",
                                                tint = NeonMint,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Paid: ${amountPaidValue.toInt()}",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CyberCyan
                                        )
                                        if (animatedDeductions > 0) {
                                            Text(
                                                text = "Cut: -$animatedDeductions",
                                                fontSize = 10.5.sp,
                                                color = RateDownRed
                                            )
                                        }
                                        if (balanceDueValue > 0) {
                                            Text(
                                                text = "Due: ${balanceDueValue.toInt()}",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = GoldAccent
                                            )
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            prefillAddItemName = ""
                                            showAddDialog = true
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("calc_add_custom_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Add Custom Item",
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("Item", fontSize = 11.sp, maxLines = 1)
                                    }

                                    Button(
                                        onClick = {
                                            if (lotItems.isEmpty()) {
                                                Toast.makeText(context, "Lot is empty. Add scrap items first.", Toast.LENGTH_SHORT).show()
                                            } else {
                                                val cust = selectedCustomer
                                                val inv = viewModel.generatePosInvoice(
                                                    context = context,
                                                    customerName = cust?.name ?: "Walk-in Seller",
                                                    customerPhone = cust?.phone ?: "N/A",
                                                    customerCity = cust?.city ?: "Pakpattan",
                                                    transactionType = transactionType,
                                                    paymentStatus = effectivePaymentStatus,
                                                    amountPaid = amountPaidValue
                                                )
                                                activeInvoiceForReceipt = inv
                                                if (inv.isAdminVerified) {
                                                    viewModel.clearLot()
                                                    hasCustomPaidAmount = false
                                                    amountPaidInput = ""
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("generate_pos_invoice_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isAdminMode) "POS Bill" else "Estimate",
                                            color = Color.Black,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Black,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            if (isAdminMode && selectedCustomer != null && (prevCustomerUdhaar > 0 || balanceDueValue > 0)) {
                                Surface(
                                    color = if (projectedTotalKhata > 0) RateDownRed.copy(alpha = 0.14f) else NeonMint.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "سابقہ ادھار: Rs. ${prevCustomerUdhaar.toInt()} • بل بقایا: Rs. ${balanceDueValue.toInt()} • کل کھاتہ: Rs. ${projectedTotalKhata.toInt()}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (projectedTotalKhata > 0) RateDownRed else NeonMint,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .padding(horizontal = 6.dp, vertical = 3.dp)
                                            .testTag("pos_running_khata_banner")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedContent(
            targetState = posSubTab,
            transitionSpec = {
                (fadeIn(tween(150, easing = EaseOut)) +
                    slideInVertically(tween(150, easing = EaseOut)) { it / 28 })
                    .togetherWith(fadeOut(tween(120, easing = EaseOut)))
            },
            label = "pos_subtab_content",
            modifier = Modifier.fillMaxSize()
        ) { activeSubTab ->
            if (activeSubTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("pos_main_lazy_column"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. Quick Bill Search FIRST (Stays fully visible above soft keyboard!)
                    item {
                        QuickBillSearchCard(
                            query = quickSearchQuery,
                            onQueryChange = { quickSearchQuery = it },
                            mandiRates = liveMandiRates,
                            rememberedItems = rememberedItemsForCustomer,
                            selectedCustomer = selectedCustomer,
                            isAdminMode = isAdminMode,
                            autoApplyLastRate = autoApplyCustomerLastRate,
                            onToggleAutoApplyLastRate = { enabled ->
                                viewModel.setAutoApplyCustomerLastRate(context, enabled)
                            },
                            onAddRateItem = { rateItem ->
                                val remembered = if (isAdminMode) {
                                    viewModel.getCustomerLastRateForItem(selectedCustomer, rateItem.name)
                                } else null
                                viewModel.addRateToLot(rateItem, 1.0)
                                quickSearchQuery = ""
                                focusManager.clearFocus()
                                if (autoApplyCustomerLastRate && remembered != null) {
                                    Toast.makeText(
                                        context,
                                        "Added ${rateItem.name.take(20)} @ ${selectedCustomer?.name}'s Last Rate: Rs. ${remembered.lastRatePkr.toInt()}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onAddRememberedCustomItem = { rec ->
                                val matchingRate = liveMandiRates.firstOrNull {
                                    it.name.trim().equals(rec.itemName.trim(), ignoreCase = true)
                                }
                                if (matchingRate != null) {
                                    viewModel.addRateToLot(matchingRate, 1.0, useCustomerLastRate = true)
                                } else {
                                    viewModel.addCustomLotItem(
                                        name = rec.itemName,
                                        unit = rec.unit,
                                        pricePkr = rec.lastRatePkr,
                                        quantity = 1.0,
                                        deduction = rec.lastDeductionPercent
                                    )
                                }
                                quickSearchQuery = ""
                                focusManager.clearFocus()
                            },
                            onAddCustomFromQuery = { customName ->
                                prefillAddItemName = customName
                                quickSearchQuery = ""
                                focusManager.clearFocus()
                                showAddDialog = true
                            },
                            icCatalog = allIcCatalog,
                            isUrdu = isUrdu,
                            onAddDecodedIc = { chip ->
                                val capLabel = IcDecoderEngine.getDisplayCapacityLabel(chip)
                                val remembered = if (isAdminMode) {
                                    viewModel.getCustomerLastRateForItem(selectedCustomer, "IC: ${chip.partNumber} ($capLabel)")
                                } else null
                                viewModel.addDecodedIcToLot(chip, 1.0)
                                quickSearchQuery = ""
                                focusManager.clearFocus()
                                val shownPrice = if (autoApplyCustomerLastRate && remembered != null) {
                                    remembered.lastRatePkr
                                } else {
                                    chip.scrapValuePkr
                                }
                                Toast.makeText(
                                    context,
                                    if (isUrdu) "✓ ${chip.partNumber} ($capLabel) — Rs. ${shownPrice.toInt()} بل میں شامل ہو گیا"
                                    else "✓ Added ${chip.partNumber} ($capLabel) — Rs. ${shownPrice.toInt()} to bill",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onOpenIcCamera = {
                                focusManager.clearFocus()
                                showIcScannerDialog = true
                            }
                        )
                    }

                    // 2. Cart Items (Immediately beneath Quick Search)
                    if (lotItems.isEmpty()) {
                        item {
                            Surface(
                                color = PureWhite.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.08f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isUrdu) "اوپر سرچ سے آئیٹم 1-کلک میں شامل کریں" else "Tap above to search & add items in 1 tap",
                                        fontSize = 11.5.sp,
                                        color = PureWhite.copy(alpha = 0.65f),
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!isPosFocusMode) {
                                        TextButton(onClick = onNavigateToRates) {
                                            Text("Rates", fontSize = 11.sp, color = CyberCyan)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(lotItems, key = { it.id }) { item ->
                            val lastRateRec = if (isAdminMode && !item.name.startsWith("VIP Loyalty Bonus")) {
                                viewModel.getCustomerLastRateForItem(selectedCustomer, item.name)
                            } else null
                            val catalogRate = liveMandiRates.firstOrNull {
                                it.name.trim().equals(item.name.trim(), ignoreCase = true)
                            }?.pricePkr
                            LotItemRowCard(
                                item = item,
                                customerLastRate = lastRateRec,
                                mandiRatePkr = catalogRate,
                                onQuantityChanged = { newQty -> viewModel.updateLotItemQuantity(item.id, newQty) },
                                onEditItem = { editingLotItem = item },
                                onApplyRate = { newPrice ->
                                    viewModel.updateLotItem(item.id, newPrice, item.quantity, item.deductionPercent, item.unit)
                                },
                                onRemove = { viewModel.removeLotItem(item.id) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = tween(140, easing = EaseOut),
                                    fadeOutSpec = tween(120, easing = EaseOut),
                                    placementSpec = FastMotion.placementSpring()
                                )
                            )
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        viewModel.clearLot()
                                        hasCustomPaidAmount = false
                                        amountPaidInput = ""
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = RateDownRed),
                                    modifier = Modifier.testTag("clear_lot_button")
                                ) {
                                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isUrdu) "بل صاف کریں" else "Clear Lot", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    // 3. Transaction Type, Payment Mode & Paid Today (Compact)
                    item {
                        Surface(
                            color = GlassCardBg,
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassCardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChip(
                                        selected = transactionType.startsWith("Purchase"),
                                        onClick = { transactionType = "Purchase (خریداری)" },
                                        label = { Text("خریداری (Buy)", fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonMint.copy(alpha = 0.2f),
                                            selectedLabelColor = NeonMint
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = transactionType.startsWith("Sale"),
                                        onClick = { transactionType = "Sale (فروخت)" },
                                        label = { Text("فروخت (Sell)", fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CyberCyan.copy(alpha = 0.2f),
                                            selectedLabelColor = CyberCyan
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf("Cash (نقد)", "Online (آنلائن)", "Udhaar (ادھار)").forEach { mode ->
                                        val isSelected = paymentMode == mode
                                        Surface(
                                            color = if (isSelected) GoldAccent.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.04f),
                                            shape = RoundedCornerShape(8.dp),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (isSelected) GoldAccent else PureWhite.copy(alpha = 0.1f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    paymentMode = mode
                                                    hasCustomPaidAmount = false
                                                    amountPaidInput = if (mode.startsWith("Udhaar")) {
                                                        "0"
                                                    } else {
                                                        if (netPayable > 0.0) netPayable.toInt().toString() else ""
                                                    }
                                                }
                                                .testTag("pos_payment_mode_${mode.substringBefore(" ").lowercase()}")
                                        ) {
                                            Text(
                                                text = mode,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = if (isSelected) GoldAccent else PureWhite.copy(alpha = 0.7f),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 7.dp)
                                            )
                                        }
                                    }
                                }

                                if (lotItems.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = if (hasCustomPaidAmount) amountPaidInput else amountPaidValue.toInt().toString(),
                                            onValueChange = {
                                                hasCustomPaidAmount = true
                                                amountPaidInput = it
                                            },
                                            label = { Text("Paid Today (PKR)", fontSize = 11.sp) },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1.2f)
                                                .testTag("pos_amount_paid_input")
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Surface(
                                                    color = NeonMint.copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable {
                                                            hasCustomPaidAmount = true
                                                            amountPaidInput = netPayable.toInt().toString()
                                                            if (paymentMode.startsWith("Udhaar")) paymentMode = "Cash (نقد)"
                                                        }
                                                        .testTag("pos_paid_full_chip")
                                                ) {
                                                    Text(
                                                        text = "Full",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = NeonMint,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 5.dp)
                                                    )
                                                }
                                                Surface(
                                                    color = GoldAccent.copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable {
                                                            hasCustomPaidAmount = true
                                                            amountPaidInput = (netPayable / 2.0).toInt().toString()
                                                        }
                                                        .testTag("pos_paid_half_chip")
                                                ) {
                                                    Text(
                                                        text = "50%",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = GoldAccent,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 5.dp)
                                                    )
                                                }
                                                Surface(
                                                    color = RateDownRed.copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(6.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable {
                                                            hasCustomPaidAmount = true
                                                            amountPaidInput = "0"
                                                            paymentMode = "Udhaar (ادھار)"
                                                        }
                                                        .testTag("pos_paid_zero_chip")
                                                ) {
                                                    Text(
                                                        text = "0 Udhaar",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = RateDownRed,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.padding(vertical = 5.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (balanceDueValue > 0) "Bill Udhaar: Rs. ${balanceDueValue.toInt()}" else "Full Paid ✓",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (balanceDueValue > 0) RateDownRed else NeonMint,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Optional Secondary Tools (Collapsed behind toggle in Focus mode so screen stays clean)
                    item {
                        if (isPosFocusMode && !showMorePosToolsInFocus) {
                            Surface(
                                color = PureWhite.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.1f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showMorePosToolsInFocus = true }
                            ) {
                                Text(
                                    text = if (isUrdu) "🧰 مزید ٹولز (وائس بل، گریڈر، کوٹیشن، ہسٹری)" else "🧰 More Tools (Voice Bill, Grader, Save Quote, History)",
                                    fontSize = 11.sp,
                                    color = PureWhite.copy(alpha = 0.65f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = CyberCyan.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (lotItems.isEmpty()) {
                                                Toast.makeText(context, "Add items first before saving quote", Toast.LENGTH_SHORT).show()
                                            } else {
                                                showSaveQuoteDialog = true
                                            }
                                        }
                                        .testTag("calc_save_quote_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(14.dp))
                                        Text("Save Quote", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberCyan)
                                    }
                                }

                                Surface(
                                    color = GoldAccent.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showGraderDialog = true }
                                        .testTag("open_board_grader_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Tune, contentDescription = "Board Lot Grader", tint = GoldAccent, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = if (isUrdu) "🔍 بورڈ گریڈر" else "🔍 Board Grader",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = GoldAccent
                                        )
                                    }
                                }

                                Surface(
                                    color = CyberCyan.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showVoiceBillDialog = true }
                                        .testTag("open_voice_bill_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Mic, contentDescription = "Voice to Bill", tint = CyberCyan, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = if (isUrdu) "🎙️ آواز بل" else "🎙️ Voice Bill",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberCyan
                                        )
                                    }
                                }

                                if (isAdminMode && selectedCustomer != null && differingCustomerLastRatesCount > 0) {
                                    Surface(
                                        color = CyberCyan.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                val count = viewModel.applyCustomerLastRatesToCurrentLot(selectedCustomer)
                                                if (count > 0) {
                                                    Toast.makeText(
                                                        context,
                                                        "Applied ${selectedCustomer?.name}'s last rate on $count item(s)!",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                            .testTag("apply_customer_last_rates_btn")
                                    ) {
                                        Text(
                                            text = "📌 Apply Last ($differingCustomerLastRatesCount)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberCyan,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                        )
                                    }
                                }

                                val selCustForVip = selectedCustomer
                                val vipEval = selCustForVip?.let { CustomerLoyaltyEngine.evaluate(it) }
                                if (isAdminMode && selCustForVip != null && vipEval != null && vipEval.tier != LoyaltyTier.STANDARD && lotItems.isNotEmpty()) {
                                    Surface(
                                        color = EmeraldPrimary.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                if (viewModel.applyVipBonusToCurrentLot(selCustForVip)) {
                                                    Toast.makeText(
                                                        context,
                                                        "${vipEval.tier.emoji} Applied ${vipEval.tier.bonusPercent}% VIP Bonus + 0% Cut!",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                            .testTag("apply_vip_bonus_button")
                                    ) {
                                        Text(
                                            text = "${vipEval.tier.emoji} VIP +${vipEval.tier.bonusPercent}%",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = NeonMint,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                                        )
                                    }
                                }

                                if (isPosFocusMode) {
                                    TextButton(onClick = { showMorePosToolsInFocus = false }) {
                                        Text("Hide", fontSize = 10.5.sp, color = PureWhite.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(64.dp))
                    }
                }
            } else if (activeSubTab == 1) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 70.dp)
                ) {
                    item {
                        PreciousMetalsCalculator(viewModel = viewModel)
                    }
                }
            } else {
                SavedQuotesPanel(
                    quotes = savedQuotes,
                    isUrdu = isUrdu,
                    onLoadIntoPos = { quote ->
                        viewModel.loadQuoteIntoLot(quote)
                        posSubTab = 0
                        Toast.makeText(context, "Loaded ${quote.customerName} into POS", Toast.LENGTH_SHORT).show()
                    },
                    onUpdateStatus = { quoteId, nextStatus ->
                        viewModel.updateQuoteStatus(context, quoteId, nextStatus)
                    },
                    onShareWhatsApp = { quote ->
                        viewModel.shareQuoteToWhatsApp(context, quote)
                    },
                    onDeleteQuote = { quoteId ->
                        viewModel.deleteSavedQuote(context, quoteId)
                    }
                )
            }
        }
    }

    // Save Quote / Khata Dialog (Available for all customers)
    if (showSaveQuoteDialog) {
        var lotTitleInput by remember {
            mutableStateOf(
                selectedCustomer?.name
                    ?: viewModel.getRegisteredCustomerName(context).ifBlank { "My Board Lot" }
            )
        }
        var notesInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveQuoteDialog = false },
            title = { Text(if (isUrdu) "کوٹیشن محفوظ کریں" else "Save Deal Quote", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${lotItems.size} Items • Net: Rs. ${netPayable.toInt()} PKR",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    OutlinedTextField(
                        value = lotTitleInput,
                        onValueChange = { lotTitleInput = it },
                        label = { Text("Seller / Shop / Lot Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Notes (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.saveCurrentLotAsQuote(
                            context = context,
                            customerLabel = lotTitleInput,
                            city = selectedCity.cityName,
                            notes = notesInput,
                            status = "Pending"
                        )
                        showSaveQuoteDialog = false
                        posSubTab = 2
                        Toast.makeText(
                            context,
                            if (isUrdu) "کوٹیشن محفوظ ہو گئی!" else "Quote saved to your Khata!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Save Quote", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSaveQuoteDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Edit Lot Item Dialog (Rate, Qty, Cut %, Last Rate vs Mandi Rate)
    editingLotItem?.let { target ->
        val lastRec = if (isAdminMode && !target.name.startsWith("VIP Loyalty Bonus")) {
            viewModel.getCustomerLastRateForItem(selectedCustomer, target.name)
        } else null
        val mandiPkr = liveMandiRates.firstOrNull {
            it.name.trim().equals(target.name.trim(), ignoreCase = true)
        }?.pricePkr
        EditLotItemDialog(
            item = target,
            customerLastRate = lastRec,
            mandiRatePkr = mandiPkr,
            onSave = { newRate, newQty, newDed, newUnit ->
                viewModel.updateLotItem(target.id, newRate, newQty, newDed, newUnit)
                editingLotItem = null
            },
            onDismiss = { editingLotItem = null }
        )
    }

    // Add Custom / Quick Item Dialog with Catalog Suggestions & Customer Last Rate Lookup
    if (showAddDialog) {
        var nameInput by remember(showAddDialog, prefillAddItemName) { mutableStateOf(prefillAddItemName) }
        var unitInput by remember { mutableStateOf("Piece") }
        var rateInput by remember { mutableStateOf("") }
        var qtyInput by remember { mutableStateOf("1") }
        var deductionInput by remember { mutableStateOf("0") }

        val matchedLastRate = remember(nameInput, selectedCustomer, customerLastRates, posInvoices, isAdminMode) {
            if (isAdminMode && nameInput.isNotBlank()) {
                viewModel.getCustomerLastRateForItem(selectedCustomer, nameInput)
            } else null
        }
        val matchedMandiRate = remember(nameInput, liveMandiRates) {
            val clean = nameInput.trim()
            if (clean.isBlank()) null
            else liveMandiRates.firstOrNull { it.name.trim().equals(clean, ignoreCase = true) }
        }
        val suggestions = remember(nameInput, liveMandiRates) {
            val q = nameInput.trim().lowercase(Locale.ROOT)
            if (q.isEmpty()) liveMandiRates.take(5)
            else liveMandiRates.filter {
                it.name.lowercase(Locale.ROOT).contains(q) || it.urduName.lowercase(Locale.ROOT).contains(q)
            }.take(5)
        }

        Dialog(
            onDismissRequest = { showAddDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassCardBorder),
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Add Scrap / IC Item", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        IconButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                        }
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Item Name (e.g. 5G Board, Copper, CPU)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_item_name_input")
                    )

                    if (suggestions.isNotEmpty() && matchedMandiRate == null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            suggestions.forEach { sug ->
                                val sugLast = if (isAdminMode) {
                                    viewModel.getCustomerLastRateForItem(selectedCustomer, sug.name)
                                } else null
                                val sugPrice = if (autoApplyCustomerLastRate && sugLast != null) sugLast.lastRatePkr else sug.pricePkr
                                Surface(
                                    color = if (sugLast != null) CyberCyan.copy(alpha = 0.16f) else PureWhite.copy(alpha = 0.06f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        if (sugLast != null) CyberCyan.copy(alpha = 0.5f) else PureWhite.copy(alpha = 0.12f)
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            nameInput = sug.name
                                            unitInput = sug.unit
                                            rateInput = sugPrice.toInt().toString()
                                            if (sugLast != null && sugLast.lastDeductionPercent > 0.0) {
                                                deductionInput = sugLast.lastDeductionPercent.toInt().toString()
                                            }
                                        }
                                ) {
                                    Text(
                                        text = "${sug.name.take(18)} • Rs.${sugPrice.toInt()}",
                                        fontSize = 10.sp,
                                        color = if (sugLast != null) CyberCyan else PureWhite,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (matchedLastRate != null || matchedMandiRate != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (matchedLastRate != null) {
                                FilterChip(
                                    selected = rateInput == matchedLastRate.lastRatePkr.toInt().toString(),
                                    onClick = { rateInput = matchedLastRate.lastRatePkr.toInt().toString() },
                                    label = { Text("📌 Last: Rs. ${matchedLastRate.lastRatePkr.toInt()}", fontSize = 10.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                                        selectedLabelColor = CyberCyan
                                    )
                                )
                            }
                            if (matchedMandiRate != null) {
                                FilterChip(
                                    selected = rateInput == matchedMandiRate.pricePkr.toInt().toString(),
                                    onClick = { rateInput = matchedMandiRate.pricePkr.toInt().toString() },
                                    label = { Text("📊 Mandi: Rs. ${matchedMandiRate.pricePkr.toInt()}", fontSize = 10.5.sp) }
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = rateInput,
                            onValueChange = { rateInput = it },
                            label = { Text("Rate (PKR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_item_rate_input")
                        )
                        OutlinedTextField(
                            value = unitInput,
                            onValueChange = { unitInput = it },
                            label = { Text("Unit (Pc/KG)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = qtyInput,
                            onValueChange = { qtyInput = it },
                            label = { Text("Quantity") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("add_item_qty_input")
                        )
                        OutlinedTextField(
                            value = deductionInput,
                            onValueChange = { deductionInput = it },
                            label = { Text("Deduction %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        listOf("0.5", "1", "2", "5", "10", "20").forEach { preset ->
                            Surface(
                                color = if (qtyInput == preset) NeonMint.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { qtyInput = preset }
                            ) {
                                Text(
                                    text = "${preset}x",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (qtyInput == preset) NeonMint else PureWhite.copy(alpha = 0.8f),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val rate = rateInput.toDoubleOrNull()
                                val qty = qtyInput.toDoubleOrNull()
                                val ded = (deductionInput.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 90.0)
                                when {
                                    rate == null || !rate.isFinite() || rate <= 0.0 || rate > 100_000_000.0 -> {
                                        Toast.makeText(context, "Please enter a valid rate in PKR", Toast.LENGTH_SHORT).show()
                                    }
                                    qty == null || !qty.isFinite() || qty <= 0.0 || qty > 1_000_000.0 -> {
                                        Toast.makeText(context, "Please enter a valid quantity", Toast.LENGTH_SHORT).show()
                                    }
                                    else -> {
                                        val finalName = if (nameInput.isNotBlank()) nameInput.trim() else "Custom Scrap Item"
                                        viewModel.addCustomLotItem(finalName, unitInput.ifBlank { "Piece" }, rate, qty, ded)
                                        showAddDialog = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("confirm_add_item_button")
                        ) {
                            Text("Add to Lot", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Customer Manager Dialog (Admin Only)
    if (showCustomerManager && isAdminMode) {
        CustomerManagerDialog(
            customers = customers,
            selectedCustomer = selectedCustomer,
            savedRateCountForCustomer = { cust -> viewModel.getCustomerRememberedItems(cust).size },
            onSelect = { cust ->
                viewModel.selectCustomer(cust)
                showCustomerManager = false
            },
            onSelectWalkIn = {
                viewModel.selectCustomer(null)
                showCustomerManager = false
            },
            onAddCustomer = { newCust ->
                viewModel.addOrUpdateCustomer(context, newCust)
            },
            onDeleteCustomer = { id ->
                viewModel.deleteCustomer(context, id)
            },
            onShareLedger = { cust ->
                viewModel.shareCustomerLedgerWhatsApp(context, cust)
            },
            onReceivePayment = { cust, amount, method, sendWa ->
                viewModel.recordCustomerPayment(context, cust, amount, method, sendWa)
            },
            onOpenOverdueReminders = {
                showOverdueRemindersDialog = true
            },
            onDismiss = { showCustomerManager = false }
        )
    }

    if (showOverdueRemindersDialog && isAdminMode) {
        OverdueUdhaarReminderDialog(
            viewModel = viewModel,
            onDismiss = { showOverdueRemindersDialog = false }
        )
    }

    if (isAdminMode) {
        invoiceIdForPhotoProof?.let { proofInvoiceId ->
            LotPhotoProofDialog(
                invoiceId = proofInvoiceId,
                isUrdu = isUrdu,
                onDismiss = { invoiceIdForPhotoProof = null }
            )
        }
    }

    val wasooliCustomer = activeCustomerForWasooli
    if (wasooliCustomer != null && isAdminMode) {
        ReceiveWasooliDialog(
            customer = wasooliCustomer,
            onConfirm = { amount, method, sendWa ->
                viewModel.recordCustomerPayment(context, wasooliCustomer, amount, method, sendWa)
                activeCustomerForWasooli = null
            },
            onDismiss = { activeCustomerForWasooli = null }
        )
    }

    // Digital POS Receipt Dialog
    activeInvoiceForReceipt?.let { invoice ->
        val isOfficialBill = invoice.isOfficialVerified()
        AlertDialog(
            onDismissRequest = { activeInvoiceForReceipt = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isOfficialBill) "VERIFIED POS BILL RECEIPT" else "CUSTOMER SELF-ESTIMATE SLIP",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp,
                            color = if (isOfficialBill) NeonMint else GoldAccent
                        )
                        Text(
                            text = invoice.invoiceId,
                            fontSize = 12.sp,
                            color = if (isOfficialBill) CyberCyan else GoldAccent
                        )
                    }
                    IconButton(onClick = { activeInvoiceForReceipt = null }, modifier = Modifier.size(48.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Surface(
                            color = if (isOfficialBill) NeonMint.copy(alpha = 0.14f) else GoldAccent.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isOfficialBill) NeonMint.copy(alpha = 0.55f) else GoldAccent.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("receipt_verification_badge")
                        ) {
                            Text(
                                text = if (isOfficialBill) {
                                    "✅ OFFICIAL VERIFIED DEALER BILL (ملک موبائل تصدیق شدہ بل)"
                                } else {
                                    "⚠️ UNVERIFIED ESTIMATE (کچا اندازہ بل) — Official MLK-... tasdeeq ke baghair qabil-e-qabool nahi"
                                },
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOfficialBill) NeonMint else GoldAccent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    item {
                        Surface(
                            color = PureWhite.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = PureWhite
                                )
                                Text(
                                    text = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION },
                                    fontSize = 11.sp,
                                    color = PureWhite.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "Date: ${SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.getDefault()).format(Date(invoice.timestamp))}",
                                    fontSize = 10.sp,
                                    color = PureWhite.copy(alpha = 0.5f)
                                )
                                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = PureWhite.copy(alpha = 0.1f))
                                Text(
                                    text = "Customer: ${invoice.customerName} (${invoice.customerCity})",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = CyberCyan
                                )
                                Text(
                                    text = "Phone: ${invoice.customerPhone} • Type: ${invoice.transactionType}",
                                    fontSize = 11.sp,
                                    color = PureWhite.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "Payment Mode: ${invoice.paymentStatus}",
                                    fontSize = 11.sp,
                                    color = GoldAccent
                                )
                            }
                        }
                    }

                    item {
                        Text("ITEM DETAILS", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PureWhite.copy(alpha = 0.6f))
                    }

                    items(invoice.items) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = PureWhite)
                                Text(
                                    "${item.quantity} ${item.unit} @ Rs. ${item.unitPricePkr.toInt()}" +
                                            if (item.deductionPercent > 0) " (-${item.deductionPercent}%)" else "",
                                    fontSize = 10.sp,
                                    color = PureWhite.copy(alpha = 0.6f)
                                )
                            }
                            Text(
                                "Rs. ${item.netTotal.toInt()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonMint
                            )
                        }
                    }

                    item {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = PureWhite.copy(alpha = 0.1f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Gross Total:", fontSize = 12.sp, color = PureWhite.copy(alpha = 0.7f))
                            Text("Rs. ${invoice.grossTotalPkr.toInt()}", fontSize = 12.sp, color = PureWhite)
                        }
                        if (invoice.totalDeductionPkr > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Deductions:", fontSize = 12.sp, color = RateDownRed)
                                Text("-Rs. ${invoice.totalDeductionPkr.toInt()}", fontSize = 12.sp, color = RateDownRed)
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("NET PAYABLE:", fontSize = 13.sp, fontWeight = FontWeight.Black, color = NeonMint)
                            Text("Rs. ${invoice.netPayablePkr.toInt()} PKR", fontSize = 13.sp, fontWeight = FontWeight.Black, color = NeonMint)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Amount Paid:", fontSize = 12.sp, color = PureWhite.copy(alpha = 0.8f))
                            Text("Rs. ${invoice.amountPaidPkr.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PureWhite)
                        }
                        if (invoice.balanceDuePkr > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Is Bill Ka Udhaar (اس بل کا بقایا):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                                Text("Rs. ${invoice.balanceDuePkr.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoldAccent)
                            }
                        }
                        if (invoice.previousKhataBalancePkr > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Previous Khata (سابقہ ادھار):", fontSize = 11.5.sp, color = PureWhite.copy(alpha = 0.75f))
                                Text("Rs. ${invoice.previousKhataBalancePkr.toInt()}", fontSize = 11.5.sp, color = PureWhite.copy(alpha = 0.75f))
                            }
                        }
                        if (invoice.totalKhataBalancePkr > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("TOTAL KHATA BAKAYA (کل بقایا ادھار):", fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = RateDownRed)
                                Text("Rs. ${invoice.totalKhataBalancePkr.toInt()}", fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = RateDownRed)
                            }
                        } else if (invoice.previousKhataBalancePkr > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Khata Status:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeonMint)
                                Text("ALL CLEAR (Rs. 0)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeonMint)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.shareInvoiceSlipWhatsApp(context, invoice, invoice.customerPhone)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("pos_receipt_whatsapp_btn")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send WhatsApp Bill to Customer", color = Color.White, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { InvoicePdfPrinter.shareInvoicePdf(context, invoice) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pos_receipt_pdf_btn")
                        ) {
                            Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "Save or Share PDF", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF Bill", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = { InvoicePdfPrinter.printInvoice(context, invoice) },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("pos_receipt_print_btn")
                        ) {
                            Icon(imageVector = Icons.Default.Print, contentDescription = "Print Bill", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Print", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = { activeThermalInvoice = invoice },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .heightIn(min = 48.dp)
                                .testTag("pos_receipt_thermal_btn")
                        ) {
                            Text("Thermal Img", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isAdminMode) {
                            OutlinedButton(
                                onClick = {
                                    invoiceIdForPhotoProof = invoice.invoiceId
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("pos_receipt_photo_proof_btn")
                            ) {
                                Icon(imageVector = Icons.Default.AddAPhoto, contentDescription = "Lot Photo Proof", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isUrdu) "تصویری ثبوت" else "Photo Proof", fontSize = 11.sp)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.shareInvoiceSlipWhatsApp(
                                    context,
                                    invoice,
                                    ScrapRepository.dealerWhatsapp1.value.ifBlank { ScrapRepository.DEALER_WHATSAPP_1 }
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }, fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.clearLot()
                                hasCustomPaidAmount = false
                                amountPaidInput = ""
                                paymentMode = "Cash (نقد)"
                                activeInvoiceForReceipt = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Done & Clear", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            },
            dismissButton = {}
        )
    }

    activeThermalInvoice?.let { thermalInvoice ->
        ThermalReceiptDialog(
            invoice = thermalInvoice,
            viewModel = viewModel,
            onDismiss = { activeThermalInvoice = null }
        )
    }

    if (showDailyMandiSummary) {
        DailyMandiSummaryDialog(
            invoices = posInvoices,
            viewModel = viewModel,
            onDismiss = { showDailyMandiSummary = false }
        )
    }

    if (showGraderDialog) {
        BoardLotGraderDialog(
            viewModel = viewModel,
            onDismiss = { showGraderDialog = false }
        )
    }

    if (showVoiceBillDialog) {
        VoiceToBillDialog(
            viewModel = viewModel,
            onDismiss = { showVoiceBillDialog = false }
        )
    }

    if (showIcScannerDialog) {
        CameraChipScannerDialog(
            onDismiss = { showIcScannerDialog = false },
            isUrdu = isUrdu,
            onChipScanned = { chipCode ->
                val decoded = runCatching {
                    IcDecoderEngine.applyLiveRates(IcDecoderEngine.decode(chipCode))
                }.getOrNull()
                showIcScannerDialog = false
                if (decoded != null &&
                    !IcDecoderEngine.isUnverifiedChip(decoded) &&
                    !IcDecoderEngine.isDiscreteRamChip(decoded) &&
                    decoded.scrapValuePkr > 0.0
                ) {
                    val capLabel = IcDecoderEngine.getDisplayCapacityLabel(decoded)
                    val remembered = if (isAdminMode) {
                        viewModel.getCustomerLastRateForItem(selectedCustomer, "IC: ${decoded.partNumber} ($capLabel)")
                    } else null
                    val shownPrice = if (autoApplyCustomerLastRate && remembered != null) {
                        remembered.lastRatePkr
                    } else {
                        decoded.scrapValuePkr
                    }
                    viewModel.addDecodedIcToLot(decoded, 1.0)
                    quickSearchQuery = ""
                    focusManager.clearFocus()
                    Toast.makeText(
                        context,
                        if (isUrdu) "✓ ${decoded.partNumber} ($capLabel) — Rs. ${shownPrice.toInt()} بل میں شامل"
                        else "✓ Added ${decoded.partNumber} ($capLabel) — Rs. ${shownPrice.toInt()} to bill",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    quickSearchQuery = chipCode
                    val msg = when {
                        decoded != null && IcDecoderEngine.isDiscreteRamChip(decoded) ->
                            if (isUrdu) "${decoded.partNumber} صرف RAM ہے (Rs. 0)" else "${decoded.partNumber} is RAM-only (Rs. 0)"
                        else ->
                            if (isUrdu) "$chipCode بل سرچ میں ڈال دیا گیا — تصدیق کریں" else "Loaded $chipCode in billing search"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onMultiChipsAddToLot = { storageChips ->
                viewModel.addMultiChipsToLot(storageChips)
                showIcScannerDialog = false
                quickSearchQuery = ""
                focusManager.clearFocus()
                Toast.makeText(
                    context,
                    if (isUrdu) "✓ ${storageChips.size} اسٹوریج آئی سی بل میں شامل"
                    else "✓ Added ${storageChips.size} storage IC(s) to bill",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onSendBoardWhatsApp = { msg ->
                viewModel.contactAliMalikWhatsApp(context, msg)
            },
            onSearchOnline = { code ->
                quickSearchQuery = code
                viewModel.searchUnknownIcOnline(context, code)
                showIcScannerDialog = false
                Toast.makeText(
                    context,
                    if (isUrdu) "$code کی آن لائن تلاش شروع — ملتے ہی یہاں دکھے گا"
                    else "Searching $code online — will appear here when found",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    // Recent Invoices History Dialog
    if (showRecentInvoices) {
        AlertDialog(
            onDismissRequest = { showRecentInvoices = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Past Invoices (${posInvoices.size})", fontWeight = FontWeight.Bold)
                    IconButton(onClick = { showRecentInvoices = false }, modifier = Modifier.size(48.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }
            },
            text = {
                if (posInvoices.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                        Text("No generated invoices yet.", color = PureWhite.copy(alpha = 0.5f))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(posInvoices) { inv ->
                            Surface(
                                color = PureWhite.copy(alpha = 0.04f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.08f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        activeInvoiceForReceipt = inv
                                        showRecentInvoices = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${inv.invoiceId} • ${inv.customerName}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "${inv.items.size} items • Rs. ${inv.netPayablePkr.toInt()} (${inv.paymentStatus})",
                                            fontSize = 11.sp,
                                            color = NeonMint
                                        )
                                        if (inv.balanceDuePkr > 0 || inv.totalKhataBalancePkr > 0) {
                                            Text(
                                                text = "بقایا: Rs. ${inv.balanceDuePkr.toInt()} • کل کھاتہ: Rs. ${inv.totalKhataBalancePkr.toInt()}",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = RateDownRed
                                            )
                                        }
                                    }
                                    if (isAdminMode) {
                                        IconButton(
                                            onClick = { invoiceIdForPhotoProof = inv.invoiceId },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("invoice_photo_proof_btn_${inv.invoiceId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AddAPhoto,
                                                contentDescription = "Lot Photo Proof",
                                                tint = GoldAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { viewModel.shareInvoiceSlipWhatsApp(context, inv, inv.customerPhone) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = CyberCyan, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showRecentInvoices = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun CustomerManagerDialog(
    customers: List<Customer>,
    selectedCustomer: Customer?,
    savedRateCountForCustomer: (Customer) -> Int = { 0 },
    onSelect: (Customer) -> Unit,
    onSelectWalkIn: () -> Unit,
    onAddCustomer: (Customer) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    onShareLedger: (Customer) -> Unit,
    onReceivePayment: (Customer, Double, String, Boolean) -> Unit,
    onOpenOverdueReminders: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var onlyUdhaarFilter by remember { mutableStateOf(false) }
    var isAddingNew by remember { mutableStateOf(false) }
    var customerForWasooli by remember { mutableStateOf<Customer?>(null) }
    var customerToDelete by remember { mutableStateOf<Customer?>(null) }

    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var cityInput by remember { mutableStateOf("Pakpattan") }
    var shopInput by remember { mutableStateOf("") }
    var balanceInput by remember { mutableStateOf("0") }

    val totalMarketUdhaar = remember(customers) {
        customers.sumOf { if (it.balanceDuePkr > 0) it.balanceDuePkr else 0.0 }
    }
    val udhaarCount = remember(customers) {
        customers.count { it.balanceDuePkr > 0.0 }
    }

    val filtered = remember(customers, searchQuery, onlyUdhaarFilter) {
        val searched = if (searchQuery.isBlank()) customers
        else customers.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.phone.contains(searchQuery, ignoreCase = true) ||
                    it.city.contains(searchQuery, ignoreCase = true) ||
                    it.shopName.contains(searchQuery, ignoreCase = true)
        }
        if (onlyUdhaarFilter) {
            searched.filter { it.balanceDuePkr > 0.0 }.sortedByDescending { it.balanceDuePkr }
        } else {
            searched
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAddingNew) "Add New Customer / Dealer" else "Customer Khata (${customers.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (!isAddingNew && udhaarCount > 0) {
                        TextButton(
                            onClick = onOpenOverdueReminders,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_overdue_udhaar_reminders_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Overdue Udhaar Reminders",
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Remind ($udhaarCount)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 430.dp)
                ) {
                if (isAddingNew) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Customer Name (گاہک نام)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Phone / WhatsApp (03001234567)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = cityInput,
                                onValueChange = { cityInput = it },
                                label = { Text("City (شہر)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = shopInput,
                                onValueChange = { shopInput = it },
                                label = { Text("Shop / Lab Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = balanceInput,
                            onValueChange = { balanceInput = it },
                            label = { Text("Initial Udhaar Balance (Rs)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    KhataBakayaSummaryBanner(
                        totalCustomers = customers.size,
                        udhaarCustomersCount = udhaarCount,
                        totalBakayaUdhaarPkr = totalMarketUdhaar,
                        onlyUdhaarFilter = onlyUdhaarFilter,
                        onToggleUdhaarFilter = { onlyUdhaarFilter = it },
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search customer, phone, city...") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = PureWhite.copy(alpha = 0.5f)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )

                    // Quick Walk-in Cash Seller selection row (no Khata / no Udhaar)
                    val isWalkInSelected = selectedCustomer == null
                    Surface(
                        color = if (isWalkInSelected) NeonMint.copy(alpha = 0.14f) else PureWhite.copy(alpha = 0.04f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isWalkInSelected) NeonMint else PureWhite.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clickable { onSelectWalkIn() }
                            .testTag("select_walkin_customer_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Walk-in Cash Seller (عام گاہک)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = PureWhite
                                )
                                Text(
                                    text = "Spot cash purchase/sale without saving Khata",
                                    fontSize = 10.sp,
                                    color = PureWhite.copy(alpha = 0.6f)
                                )
                            }
                            if (isWalkInSelected) {
                                Text(
                                    text = "Active",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonMint
                                )
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    customers.isEmpty() -> "Customer Khata khali hai.\nNeeche 'Add New' button daba kar apna pehla customer add karein."
                                    onlyUdhaarFilter -> "Kisi bhi customer par بقایا ادھار nahi hai — sab khate clear hain!"
                                    else -> "\"$searchQuery\" se milta julta koi customer nahi mila."
                                },
                                fontSize = 12.sp,
                                color = PureWhite.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(filtered, key = { it.id }) { cust ->
                            val isSelected = cust.id == selectedCustomer?.id
                            val savedCount = savedRateCountForCustomer(cust)
                            Surface(
                                color = if (isSelected) NeonMint.copy(alpha = 0.15f) else PureWhite.copy(alpha = 0.04f),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSelected) NeonMint else PureWhite.copy(alpha = 0.08f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(cust) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        val custLoyalty = CustomerLoyaltyEngine.evaluate(cust)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = cust.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = PureWhite
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = custLoyalty.tier.emoji,
                                                fontSize = 11.sp
                                            )
                                            if (cust.shopName.isNotBlank()) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "(${cust.shopName})",
                                                    fontSize = 11.sp,
                                                    color = PureWhite.copy(alpha = 0.6f)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${cust.phone} • ${cust.city} • Trade: Rs. ${cust.totalPurchasedPkr.toInt()}",
                                            fontSize = 10.5.sp,
                                            color = PureWhite.copy(alpha = 0.55f)
                                        )
                                        if (savedCount > 0) {
                                            Text(
                                                text = "📌 $savedCount Saved Item Rate(s)",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = CyberCyan
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = if (cust.balanceDuePkr > 0) {
                                                    "بقایا ادھار: Rs. ${cust.balanceDuePkr.toInt()}"
                                                } else {
                                                    "کھاتہ صاف: Rs. 0"
                                                },
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (cust.balanceDuePkr > 0) RateDownRed else NeonMint
                                            )
                                            if (isSelected) {
                                                Text(
                                                    text = "Selected",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = NeonMint
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = { customerForWasooli = cust },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("customer_wasooli_btn_${cust.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(
                                                        if (cust.balanceDuePkr > 0) GoldAccent.copy(alpha = 0.22f)
                                                        else CyberCyan.copy(alpha = 0.14f),
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Payments,
                                                    contentDescription = "Record Udhaar Wasooli",
                                                    tint = if (cust.balanceDuePkr > 0) GoldAccent else CyberCyan,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = { onShareLedger(cust) },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("customer_ledger_wa_btn_${cust.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(NeonMint.copy(alpha = 0.14f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                                    contentDescription = "Send WhatsApp Ledger Statement",
                                                    tint = NeonMint,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = { customerToDelete = cust },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("customer_delete_btn_${cust.id}")
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(RateDownRed.copy(alpha = 0.14f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete Customer",
                                                    tint = RateDownRed,
                                                    modifier = Modifier.size(16.dp)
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
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAddingNew) {
                        TextButton(
                            onClick = { isAddingNew = false },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Back to List")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (nameInput.isNotBlank()) {
                                    val newCustomer = Customer(
                                        id = "CUST-" + UUID.randomUUID().toString().take(6).uppercase(),
                                        name = nameInput.trim(),
                                        phone = if (phoneInput.isNotBlank()) phoneInput.trim() else "N/A",
                                        city = if (cityInput.isNotBlank()) cityInput.trim() else "Pakpattan",
                                        shopName = shopInput.trim(),
                                        balanceDuePkr = (balanceInput.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 1_000_000_000.0)
                                    )
                                    onAddCustomer(newCustomer)
                                    onSelect(newCustomer)
                                    isAddingNew = false
                                } else {
                                    Toast.makeText(context, "Please enter customer name", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Save Customer", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Close")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { isAddingNew = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add New", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    customerForWasooli?.let { wasooliTarget ->
        ReceiveWasooliDialog(
            customer = wasooliTarget,
            onConfirm = { amount, method, sendWa ->
                onReceivePayment(wasooliTarget, amount, method, sendWa)
                customerForWasooli = null
            },
            onDismiss = { customerForWasooli = null }
        )
    }

    customerToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { customerToDelete = null },
            title = {
                Text("Delete Customer?", fontWeight = FontWeight.Bold, color = RateDownRed)
            },
            text = {
                Text(
                    "Kya aap \"${target.name}\" (${target.city}) ko Customer Khata se delete karna chahte hain? Unka بقایا ادھار Rs. ${target.balanceDuePkr.toInt()} list se hat jaye ga."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCustomer(target.id)
                        customerToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RateDownRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_customer_btn")
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { customerToDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ReceiveWasooliDialog(
    customer: Customer,
    onConfirm: (Double, String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var amountInput by remember(customer.id) {
        mutableStateOf(
            if (customer.balanceDuePkr > 0) customer.balanceDuePkr.toInt().toString() else ""
        )
    }
    var paymentMethod by remember { mutableStateOf("Cash (نقد)") }
    var sendWhatsAppReceipt by remember(customer.id) {
        mutableStateOf(customer.phone.isNotBlank() && customer.phone != "N/A")
    }

    val enteredAmount = (amountInput.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 1_000_000_000.0)
    val remainingAfterPayment = (customer.balanceDuePkr - enteredAmount).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Payments,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Record Udhaar Wasooli", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("وصولی / ادائیگی ریکارڈ", fontSize = 11.sp, color = NeonMint)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = PureWhite.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = customer.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PureWhite
                        )
                        Text(
                            text = "${customer.phone} • ${customer.city}",
                            fontSize = 11.sp,
                            color = PureWhite.copy(alpha = 0.65f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Current Udhaar (موجودہ ادھار): Rs. ${customer.balanceDuePkr.toInt()} PKR",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (customer.balanceDuePkr > 0) RateDownRed else NeonMint
                        )
                    }
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Wasooli Amount (وصول شدہ رقم PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("wasooli_amount_input")
                )

                if (customer.balanceDuePkr > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = amountInput == customer.balanceDuePkr.toInt().toString(),
                            onClick = { amountInput = customer.balanceDuePkr.toInt().toString() },
                            label = { Text("Full (${customer.balanceDuePkr.toInt()})", fontSize = 11.sp) }
                        )
                        if (customer.balanceDuePkr >= 2.0) {
                            val half = (customer.balanceDuePkr / 2.0).toInt()
                            FilterChip(
                                selected = amountInput == half.toString(),
                                onClick = { amountInput = half.toString() },
                                label = { Text("Half ($half)", fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Payment Method (ادائیگی کا طریقہ)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PureWhite.copy(alpha = 0.75f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Cash (نقد)", "JazzCash/EP", "Bank").forEach { method ->
                            FilterChip(
                                selected = paymentMethod == method,
                                onClick = { paymentMethod = method },
                                label = { Text(method, fontSize = 10.sp, maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (enteredAmount > 0) {
                    Surface(
                        color = NeonMint.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (remainingAfterPayment > 0)
                                "Remaining Udhaar after Wasooli: Rs. ${remainingAfterPayment.toInt()} PKR"
                            else
                                "Khata Status: ALL CLEAR (Rs. 0 PKR)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonMint,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { sendWhatsAppReceipt = !sendWhatsAppReceipt }
                ) {
                    Checkbox(
                        checked = sendWhatsAppReceipt,
                        onCheckedChange = { sendWhatsAppReceipt = it }
                    )
                    Text(
                        text = "Send WhatsApp Wasooli Receipt",
                        fontSize = 12.sp,
                        color = PureWhite
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = (amountInput.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 1_000_000_000.0)
                    if (amt > 0.0) {
                        onConfirm(amt, paymentMethod, sendWhatsAppReceipt)
                    }
                },
                enabled = enteredAmount > 0,
                colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_wasooli_btn")
            ) {
                Text("Record Wasooli", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun LotItemRowCard(
    item: ScrapLotItem,
    customerLastRate: CustomerItemRateRecord? = null,
    mandiRatePkr: Double? = null,
    onQuantityChanged: (Double) -> Unit,
    onEditItem: () -> Unit = {},
    onApplyRate: (Double) -> Unit = {},
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedSubtotal by animateIntAsState(
        targetValue = item.netTotal.toInt(),
        animationSpec = FastMotion.easeOutEnter(140),
        label = "lot_item_subtotal"
    )
    Card(
        colors = CardDefaults.cardColors(containerColor = GlassCardBg),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, GlassCardBorder, RoundedCornerShape(12.dp))
            .clickable { onEditItem() }
            .testTag("lot_item_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "@ Rs. ${item.unitPricePkr.toInt()} / ${item.unit}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite.copy(alpha = 0.65f)
                        )
                        if (customerLastRate != null) {
                            val matchesLast = kotlin.math.abs(customerLastRate.lastRatePkr - item.unitPricePkr) <= 0.01
                            Surface(
                                color = if (matchesLast) CyberCyan.copy(alpha = 0.16f) else GoldAccent.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .clickable(enabled = !matchesLast) {
                                        onApplyRate(customerLastRate.lastRatePkr)
                                    }
                                    .testTag("lot_item_last_rate_pill_${item.id}")
                            ) {
                                Text(
                                    text = if (matchesLast) "📌 Last Rate" else "📌 Use Last: Rs.${customerLastRate.lastRatePkr.toInt()}",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (matchesLast) CyberCyan else GoldAccent,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        } else if (mandiRatePkr != null && kotlin.math.abs(mandiRatePkr - item.unitPricePkr) > 0.01) {
                            Text(
                                text = "Mandi: Rs.${mandiRatePkr.toInt()}",
                                fontSize = 9.5.sp,
                                color = PureWhite.copy(alpha = 0.45f)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditItem,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("edit_lot_item_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit rate or quantity",
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove",
                            tint = RateDownRed.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Stepper and Subtotal Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stepper + Fast +5 Chip
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PureWhite.copy(alpha = 0.05f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.1f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = { onQuantityChanged((item.quantity - 1.0).coerceAtLeast(0.5)) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = PureWhite, modifier = Modifier.size(14.dp))
                            }

                            Text(
                                text = "${if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity} ${item.unit}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                modifier = Modifier
                                    .clickable { onEditItem() }
                                    .padding(horizontal = 6.dp)
                            )

                            IconButton(
                                onClick = { onQuantityChanged(item.quantity + 1.0) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = PureWhite, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = NeonMint.copy(alpha = 0.14f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonMint.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .clickable { onQuantityChanged(item.quantity + 5.0) }
                            .testTag("lot_item_plus5_${item.id}")
                    ) {
                        Text(
                            text = "+5",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Black,
                            color = NeonMint,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                        )
                    }
                }

                // Subtotal
                Column(horizontalAlignment = Alignment.End) {
                    if (item.deductionPercent > 0) {
                        Text(
                            text = "${item.deductionPercent}% cut (-Rs. ${item.deductionAmount.toInt()})",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = RateDownRed
                        )
                    }
                    Text(
                        text = "Rs. $animatedSubtotal",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = NeonMint
                    )
                }
            }
        }
    }
}
