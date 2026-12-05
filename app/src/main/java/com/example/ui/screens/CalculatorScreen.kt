package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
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
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import com.example.ui.components.BoardLotGraderDialog
import com.example.ui.components.DailyMandiSummaryDialog
import com.example.ui.components.PreciousMetalsCalculator
import com.example.ui.components.SavedQuotesPanel
import com.example.ui.components.ThermalReceiptDialog
import com.example.ui.components.VoiceToBillDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Customer
import com.example.data.model.CustomerLoyaltyEngine
import com.example.data.model.LoyaltyTier
import com.example.data.model.PosInvoice
import com.example.data.model.ScrapLotItem
import com.example.data.repository.ScrapRepository
import com.example.ui.components.CustomerVipLoyaltyCard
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
    val lotItems by viewModel.lotItems.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val posInvoices by viewModel.posInvoices.collectAsState()
    val savedQuotes by viewModel.savedQuotes.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val isAdminMode by viewModel.isAdminMode.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()
    val personalLoyaltyStatus by viewModel.personalLoyaltyStatus.collectAsState()
    val registeredCustomerName = remember(context) { viewModel.getRegisteredCustomerName(context) }

    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember(context) { runCatching { CredentialManager.create(context) }.getOrNull() }

    var showAddDialog by remember { mutableStateOf(false) }
    var showSaveQuoteDialog by remember { mutableStateOf(false) }
    var showCustomerManager by remember { mutableStateOf(false) }
    var showRecentInvoices by remember { mutableStateOf(false) }
    var showDailyMandiSummary by remember { mutableStateOf(false) }
    var showGraderDialog by remember { mutableStateOf(false) }
    var showVoiceBillDialog by remember { mutableStateOf(false) }
    var activeInvoiceForReceipt by remember { mutableStateOf<PosInvoice?>(null) }
    var activeThermalInvoice by remember { mutableStateOf<PosInvoice?>(null) }
    var activeCustomerForWasooli by remember { mutableStateOf<Customer?>(null) }
    var posSubTab by remember { mutableStateOf(0) } // 0: Scrap POS, 1: Gold & Metal Yield, 2: Saved Quotes

    var transactionType by remember { mutableStateOf("Purchase (خریداری)") }
    var paymentMode by remember { mutableStateOf("Cash (نقد)") }
    var amountPaidInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.loadCustomers(context)
    }

    val netPayable = viewModel.totalNetPkr
    val rawPaid = amountPaidInput.toDoubleOrNull()
    val amountPaidValue = if (rawPaid != null && rawPaid.isFinite() && rawPaid >= 0.0) {
        rawPaid.coerceAtMost(1_000_000_000.0)
    } else {
        netPayable
    }
    val balanceDueValue = (netPayable - amountPaidValue).coerceAtLeast(0.0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // POS Header & Customer Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassCardBg),
            shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassCardBorder, RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Top Clean Mode Switcher & Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mode Selector: Scrap POS vs Gold Yield vs Saved Quotes
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val posTabBg by animateColorAsState(
                            targetValue = if (posSubTab == 0) NeonMint.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.04f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "pos_tab_bg"
                        )
                        val posTabBorder by animateColorAsState(
                            targetValue = if (posSubTab == 0) NeonMint else PureWhite.copy(alpha = 0.1f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "pos_tab_border"
                        )
                        val posTabText by animateColorAsState(
                            targetValue = if (posSubTab == 0) NeonMint else PureWhite.copy(alpha = 0.7f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "pos_tab_text"
                        )
                        Surface(
                            color = posTabBg,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, posTabBorder),
                            modifier = Modifier.clickable { posSubTab = 0 }
                        ) {
                            Text(
                                text = "🧾 Scrap POS",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (posSubTab == 0) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = posTabText,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }

                        val goldTabBg by animateColorAsState(
                            targetValue = if (posSubTab == 1) GoldAccent.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.04f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "gold_tab_bg"
                        )
                        val goldTabBorder by animateColorAsState(
                            targetValue = if (posSubTab == 1) GoldAccent else PureWhite.copy(alpha = 0.1f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "gold_tab_border"
                        )
                        val goldTabText by animateColorAsState(
                            targetValue = if (posSubTab == 1) GoldAccent else PureWhite.copy(alpha = 0.7f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "gold_tab_text"
                        )
                        Surface(
                            color = goldTabBg,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, goldTabBorder),
                            modifier = Modifier.clickable { posSubTab = 1 }
                        ) {
                            Text(
                                text = "⚖️ Gold Yield",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (posSubTab == 1) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = goldTabText,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }

                        val quotesTabBg by animateColorAsState(
                            targetValue = if (posSubTab == 2) CyberCyan.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.04f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "quotes_tab_bg"
                        )
                        val quotesTabBorder by animateColorAsState(
                            targetValue = if (posSubTab == 2) CyberCyan else PureWhite.copy(alpha = 0.1f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "quotes_tab_border"
                        )
                        val quotesTabText by animateColorAsState(
                            targetValue = if (posSubTab == 2) CyberCyan else PureWhite.copy(alpha = 0.7f),
                            animationSpec = FastMotion.easeOutEnter(140),
                            label = "quotes_tab_text"
                        )
                        Surface(
                            color = quotesTabBg,
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, quotesTabBorder),
                            modifier = Modifier
                                .clickable { posSubTab = 2 }
                                .testTag("calc_quotes_subtab")
                        ) {
                            Text(
                                text = "📒 Quotes (${savedQuotes.size})",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (posSubTab == 2) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = quotesTabText,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))

                    // Action buttons
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (isAdminMode) {
                                    showDailyMandiSummary = true
                                } else {
                                    viewModel.requestAdminAccess { showDailyMandiSummary = true }
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(PureWhite.copy(alpha = 0.08f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = "Daily Mandi Summary",
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (isAdminMode) {
                                    showRecentInvoices = true
                                } else {
                                    viewModel.requestAdminAccess { showRecentInvoices = true }
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(PureWhite.copy(alpha = 0.08f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "History",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (lotItems.isNotEmpty()) {
                            Surface(
                                color = NeonMint.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${lotItems.size} Items",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = NeonMint,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (posSubTab == 0) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Active Customer Card (Protected behind Admin Login)
                    if (isAdminMode) {
                        Surface(
                            color = PureWhite.copy(alpha = 0.04f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showCustomerManager = true }
                                .testTag("customer_selector_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = CyberCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = selectedCustomer?.name ?: "Walk-in Seller (عام گاہک)",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = PureWhite,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            val vipStatus = selectedCustomer?.let { CustomerLoyaltyEngine.evaluate(it) }
                                            if (vipStatus != null) {
                                                Surface(
                                                    color = GoldAccent.copy(alpha = 0.16f),
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        text = "${vipStatus.tier.emoji} ${vipStatus.tier.titleEn}",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = GoldAccent,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "${selectedCustomer?.phone ?: "No Phone"} • ${selectedCustomer?.city ?: "Pakpattan"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite.copy(alpha = 0.6f)
                                        )
                                        val selCust = selectedCustomer
                                        if (selCust != null) {
                                            val loyalty = CustomerLoyaltyEngine.evaluate(selCust)
                                            if (loyalty.nextTier != null) {
                                                Text(
                                                    text = "Trade: Rs. ${loyalty.currentVolumePkr.toInt()} • ${loyalty.remainingToNextTierPkr.toInt()} to ${loyalty.nextTier.emoji} ${loyalty.nextTier.titleEn}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                    color = CyberCyan.copy(alpha = 0.85f)
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (selectedCustomer != null && selectedCustomer!!.balanceDuePkr > 0) {
                                        Surface(
                                            color = RateDownRed.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(6.dp),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, RateDownRed.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { activeCustomerForWasooli = selectedCustomer }
                                                .testTag("active_customer_wasooli_badge")
                                        ) {
                                            Text(
                                                text = "ادھار: Rs. ${selectedCustomer!!.balanceDuePkr.toInt()} • Wasooli",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = RateDownRed,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    // 1-Click WhatsApp Customer Ledger Statement
                                    if (selectedCustomer != null) {
                                        IconButton(
                                            onClick = { viewModel.shareCustomerLedgerWhatsApp(context, selectedCustomer!!) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(NeonMint.copy(alpha = 0.16f), CircleShape)
                                                .testTag("customer_whatsapp_ledger_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Chat,
                                                contentDescription = "Send Khata Statement",
                                                tint = NeonMint,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    // POS Quick-Lock Button (Hides private customer details immediately)
                                    Surface(
                                        color = RateDownRed.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, RateDownRed.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                viewModel.lockAdminMode(context, credentialManager, coroutineScope)
                                                Toast.makeText(
                                                    context,
                                                    if (isUrdu) "کھاتہ فوری لاک ہو گیا!" else "Khata Quick-Locked! Walk-in Mode Active",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                            .testTag("pos_quick_lock_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Quick Lock Khata",
                                                tint = RateDownRed,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "Lock",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = RateDownRed
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = Icons.Default.SwapHoriz,
                                        contentDescription = "Switch Customer",
                                        tint = NeonMint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        // Standard / Public Walk-in View (Customer details protected)
                        Surface(
                            color = PureWhite.copy(alpha = 0.04f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.1f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.requestAdminAccess { showCustomerManager = true }
                                }
                                .testTag("customer_selector_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Storefront,
                                        contentDescription = null,
                                        tint = NeonMint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Walk-in Cash Sale (نقد سودا / عام گاہک)",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "🔒 Customer Khata & Udhaar Locked (Admin Login Required)",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = GoldAccent.copy(alpha = 0.85f)
                                        )
                                    }
                                }

                                Surface(
                                    color = GoldAccent.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Admin Login",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = GoldAccent
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        CustomerVipLoyaltyCard(
                            loyaltyStatus = personalLoyaltyStatus,
                            customerName = registeredCustomerName,
                            isUrdu = isUrdu,
                            onClaimVipWhatsApp = { viewModel.claimPersonalVipWhatsApp(context) }
                        )
                    }

                Spacer(modifier = Modifier.height(10.dp))

                // Transaction Type & Payment Mode Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = transactionType.startsWith("Purchase"),
                        onClick = { transactionType = "Purchase (خریداری)" },
                        label = { Text("خریداری (Purchase)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonMint.copy(alpha = 0.2f),
                            selectedLabelColor = NeonMint
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = transactionType.startsWith("Sale"),
                        onClick = { transactionType = "Sale (فروخت)" },
                        label = { Text("فروخت (Sale)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan.copy(alpha = 0.2f),
                            selectedLabelColor = CyberCyan
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Payment Mode Segment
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
                                    if (mode.startsWith("Udhaar")) {
                                        amountPaidInput = "0"
                                    } else if (mode.startsWith("Cash")) {
                                        amountPaidInput = netPayable.toInt().toString()
                                    }
                                }
                        ) {
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (isSelected) GoldAccent else PureWhite.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Big Net Payable Banner (crisp 150ms numeric roll)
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
                Surface(
                    color = NeonMint.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonMint.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TOTAL NET PAYABLE (صافی رقم)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = NeonMint
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Rs. $animatedNetPayable PKR",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                color = NeonMint
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    VoiceAnnouncer.speakLotTotal(context, lotItems.size, netPayable, isUrdu)
                                },
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(NeonMint.copy(alpha = 0.18f), CircleShape)
                                    .testTag("calc_voice_announce_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Announce Lot Total",
                                    tint = NeonMint,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Text(
                                text = "Gross: Rs. $animatedGross",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "Deductions: -Rs. $animatedDeductions",
                                style = MaterialTheme.typography.bodySmall,
                                color = RateDownRed
                            )
                            if (balanceDueValue > 0) {
                                Text(
                                    text = "Balance: Rs. ${balanceDueValue.toInt()}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldAccent
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // POS Actions: Add Item, Save Quote & Generate Invoice
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("calc_add_custom_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Add Item", fontSize = 11.sp, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            if (lotItems.isEmpty()) {
                                Toast.makeText(context, "Add items first before saving quote", Toast.LENGTH_SHORT).show()
                            } else {
                                showSaveQuoteDialog = true
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .testTag("calc_save_quote_button")
                    ) {
                        Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Save Quote", fontSize = 11.sp, color = CyberCyan, maxLines = 1)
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
                                    paymentStatus = paymentMode,
                                    amountPaid = amountPaidValue
                                )
                                activeInvoiceForReceipt = inv
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1.15f)
                            .testTag("generate_pos_invoice_button")
                    ) {
                        Icon(imageVector = Icons.Default.ReceiptLong, contentDescription = null, tint = Color.Black, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("POS Bill", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Quick Smart Tools Row: Dead Board Grader + Voice-to-Bill + VIP 0% Cut Bonus
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = GoldAccent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showGraderDialog = true }
                            .testTag("open_board_grader_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Tune, contentDescription = "Board Lot Grader", tint = GoldAccent, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (isUrdu) "🔍 ڈیڈ بورڈ گریڈر" else "🔍 Board Grader",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent
                            )
                        }
                    }

                    Surface(
                        color = CyberCyan.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showVoiceBillDialog = true }
                            .testTag("open_voice_bill_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Mic, contentDescription = "Voice to Bill", tint = CyberCyan, modifier = Modifier.size(14.dp))
                            Text(
                                text = if (isUrdu) "🎙️ آواز سے بل" else "🎙️ Voice Bill",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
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
                                text = "${vipEval.tier.emoji} VIP +${vipEval.tier.bonusPercent}% Bonus",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonMint,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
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
                // List of Lot Items
                if (lotItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = PureWhite.copy(alpha = 0.04f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.1f)),
                                modifier = Modifier.size(72.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        tint = PureWhite.copy(alpha = 0.4f),
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Scrap lot is empty",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                            Text(
                                text = "Add boards, CPUs, eMMC/UFS memory chips, or pick from Mandi Rates.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureWhite.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { showAddDialog = true },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Custom Item")
                                }
                                Button(
                                    onClick = onNavigateToRates,
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Store, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Browse Rates", color = Color.Black)
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(lotItems, key = { it.id }) { item ->
                            LotItemRowCard(
                                item = item,
                                onQuantityChanged = { newQty -> viewModel.updateLotItemQuantity(item.id, newQty) },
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                TextButton(
                                    onClick = { viewModel.clearLot() },
                                    colors = ButtonDefaults.textButtonColors(contentColor = RateDownRed),
                                    modifier = Modifier.testTag("clear_lot_button")
                                ) {
                                    Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Clear Entire Lot")
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(80.dp))
                        }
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black)
                ) {
                    Text("Save Quote", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveQuoteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Add Custom Lot Item Dialog
    if (showAddDialog) {
        var nameInput by remember { mutableStateOf("") }
        var unitInput by remember { mutableStateOf("Piece") }
        var rateInput by remember { mutableStateOf("") }
        var qtyInput by remember { mutableStateOf("1") }
        var deductionInput by remember { mutableStateOf("0") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Scrap / IC Item", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Item Name (e.g. 5G Board, Copper, CPU)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = rateInput,
                            onValueChange = { rateInput = it },
                            label = { Text("Rate (PKR)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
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
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = deductionInput,
                            onValueChange = { deductionInput = it },
                            label = { Text("Deduction %") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rate = rateInput.toDoubleOrNull()
                        val qty = qtyInput.toDoubleOrNull()
                        val ded = (deductionInput.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0).coerceIn(0.0, 100.0)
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
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black)
                ) {
                    Text("Add to Lot", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Customer Manager Dialog (Admin Only)
    if (showCustomerManager && isAdminMode) {
        CustomerManagerDialog(
            customers = customers,
            selectedCustomer = selectedCustomer,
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
            onDismiss = { showCustomerManager = false }
        )
    }

    if (activeCustomerForWasooli != null && isAdminMode) {
        ReceiveWasooliDialog(
            customer = activeCustomerForWasooli!!,
            onConfirm = { amount, method, sendWa ->
                viewModel.recordCustomerPayment(context, activeCustomerForWasooli!!, amount, method, sendWa)
                activeCustomerForWasooli = null
            },
            onDismiss = { activeCustomerForWasooli = null }
        )
    }

    // Digital POS Receipt Dialog
    if (activeInvoiceForReceipt != null) {
        val invoice = activeInvoiceForReceipt!!
        AlertDialog(
            onDismissRequest = { activeInvoiceForReceipt = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("POS BILL RECEIPT", fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text(invoice.invoiceId, fontSize = 12.sp, color = CyberCyan)
                    }
                    IconButton(onClick = { activeInvoiceForReceipt = null }, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                    }
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Surface(
                            color = PureWhite.copy(alpha = 0.05f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = ScrapRepository.DEALER_NAME,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = PureWhite
                                )
                                Text(
                                    text = ScrapRepository.DEALER_LOCATION,
                                    fontSize = 11.sp,
                                    color = PureWhite.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "Date: ${SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.getDefault()).format(Date(invoice.timestamp))}",
                                    fontSize = 10.sp,
                                    color = PureWhite.copy(alpha = 0.5f)
                                )
                                Divider(modifier = Modifier.padding(vertical = 6.dp), color = PureWhite.copy(alpha = 0.1f))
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
                        Divider(modifier = Modifier.padding(vertical = 4.dp), color = PureWhite.copy(alpha = 0.1f))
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
                                Text("Balance Due (ادھار):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RateDownRed)
                                Text("Rs. ${invoice.balanceDuePkr.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RateDownRed)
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
                            .testTag("pos_receipt_whatsapp_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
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
                                .weight(1f)
                                .testTag("pos_receipt_thermal_btn")
                        ) {
                            Text("58mm", fontSize = 11.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.shareInvoiceSlipWhatsApp(context, invoice, ScrapRepository.DEALER_WHATSAPP_1)
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Ali Malik", fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.clearLot()
                                activeInvoiceForReceipt = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text("Done & Clear", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                }
            },
            dismissButton = {}
        )
    }

    if (activeThermalInvoice != null) {
        ThermalReceiptDialog(
            invoice = activeThermalInvoice!!,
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
                    IconButton(onClick = { showRecentInvoices = false }, modifier = Modifier.size(24.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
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
                        modifier = Modifier.fillMaxWidth().height(320.dp),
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
                                    }
                                    IconButton(
                                        onClick = { viewModel.shareInvoiceSlipWhatsApp(context, inv, inv.customerPhone) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share", tint = CyberCyan, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRecentInvoices = false }) {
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
    onSelect: (Customer) -> Unit,
    onSelectWalkIn: () -> Unit,
    onAddCustomer: (Customer) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    onShareLedger: (Customer) -> Unit,
    onReceivePayment: (Customer, Double, String, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var isAddingNew by remember { mutableStateOf(false) }
    var customerForWasooli by remember { mutableStateOf<Customer?>(null) }
    var customerToDelete by remember { mutableStateOf<Customer?>(null) }

    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var cityInput by remember { mutableStateOf("Pakpattan") }
    var shopInput by remember { mutableStateOf("") }
    var balanceInput by remember { mutableStateOf("0") }

    val filtered = remember(customers, searchQuery) {
        if (searchQuery.isBlank()) customers
        else customers.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.phone.contains(searchQuery, ignoreCase = true) ||
                    it.city.contains(searchQuery, ignoreCase = true) ||
                    it.shopName.contains(searchQuery, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAddingNew) "Add New Customer / Dealer" else "Customer Khata (${customers.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(16.dp))
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                if (isAddingNew) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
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
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                text = if (customers.isEmpty()) {
                                    "Customer Khata khali hai.\nNeeche 'Add New' button daba kar apna pehla customer add karein."
                                } else {
                                    "\"$searchQuery\" se milta julta koi customer nahi mila."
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
                                            text = "${cust.phone} • ${cust.city} • ${custLoyalty.tier.titleEn}",
                                            fontSize = 11.sp,
                                            color = PureWhite.copy(alpha = 0.5f)
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            if (cust.balanceDuePkr > 0) {
                                                Text(
                                                    text = "ادھار: Rs. ${cust.balanceDuePkr.toInt()}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = RateDownRed
                                                )
                                            }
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
                                                .size(30.dp)
                                                .background(
                                                    if (cust.balanceDuePkr > 0) GoldAccent.copy(alpha = 0.22f)
                                                    else CyberCyan.copy(alpha = 0.14f),
                                                    CircleShape
                                                )
                                                .testTag("customer_wasooli_btn_${cust.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Payments,
                                                contentDescription = "Record Udhaar Wasooli",
                                                tint = if (cust.balanceDuePkr > 0) GoldAccent else CyberCyan,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { onShareLedger(cust) },
                                            modifier = Modifier
                                                .size(30.dp)
                                                .background(NeonMint.copy(alpha = 0.14f), CircleShape)
                                                .testTag("customer_ledger_wa_btn_${cust.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Chat,
                                                contentDescription = "Send WhatsApp Ledger Statement",
                                                tint = NeonMint,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = { customerToDelete = cust },
                                            modifier = Modifier
                                                .size(30.dp)
                                                .background(RateDownRed.copy(alpha = 0.14f), CircleShape)
                                                .testTag("customer_delete_btn_${cust.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Customer",
                                                tint = RateDownRed,
                                                modifier = Modifier.size(15.dp)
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
        },
        confirmButton = {
            if (isAddingNew) {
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
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black)
                ) {
                    Text("Save Customer", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { isAddingNew = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.Black)
                ) {
                    Icon(imageVector = Icons.Default.PersonAdd, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add New", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            if (isAddingNew) {
                TextButton(onClick = { isAddingNew = false }) {
                    Text("Back to List")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )

    if (customerForWasooli != null) {
        ReceiveWasooliDialog(
            customer = customerForWasooli!!,
            onConfirm = { amount, method, sendWa ->
                onReceivePayment(customerForWasooli!!, amount, method, sendWa)
                customerForWasooli = null
            },
            onDismiss = { customerForWasooli = null }
        )
    }

    if (customerToDelete != null) {
        val target = customerToDelete!!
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
                    modifier = Modifier.testTag("confirm_delete_customer_btn")
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { customerToDelete = null }) {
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
                modifier = Modifier.fillMaxWidth(),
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
                modifier = Modifier.testTag("confirm_wasooli_btn")
            ) {
                Text("Record Wasooli", color = Color.Black, fontWeight = FontWeight.Bold)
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
fun LotItemRowCard(
    item: ScrapLotItem,
    onQuantityChanged: (Double) -> Unit,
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
                    Text(
                        text = "@ Rs. ${item.unitPricePkr.toInt()} / ${item.unit}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite.copy(alpha = 0.6f)
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = RateDownRed.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Stepper and Subtotal Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stepper
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PureWhite.copy(alpha = 0.05f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.1f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = { onQuantityChanged(item.quantity - 1.0) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease", tint = PureWhite, modifier = Modifier.size(14.dp))
                        }

                        Text(
                            text = "${if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity} ${item.unit}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )

                        IconButton(
                            onClick = { onQuantityChanged(item.quantity + 1.0) },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Increase", tint = PureWhite, modifier = Modifier.size(14.dp))
                        }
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
