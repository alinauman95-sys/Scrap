package com.example.ui.components

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldContainer
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.AdminMandiToolsEngine
import kotlin.math.roundToInt

enum class AdminMandiToolId(
    val id: String,
    val titleEn: String,
    val titleUr: String
) {
    STEALTH("stealth", "🤫 Stealth Margin", "گاہک موڈ"),
    SAMPLE_LOT("sample_lot", "📦 Sample Lot", "بوری سیمپل"),
    LAPTOP_BUNDLE("laptop_bundle", "💻 Laptop Grader", "لیپ ٹاپ پرزہ"),
    KHATA_LEDGER("khata_ledger", "📒 Khata PDF", "کھاتہ بیان"),
    FRAUD_GUIDE("fraud_guide", "🔍 Fraud Guide", "فراڈ چیک"),
    GOLD_COPPER("gold_copper", "🪙 Gold/Copper", "سونا/تانبا"),
    SAFE_MARGIN("safe_margin", "🤫 Buy Limit", "سیف ریٹ"),
    CASH_DRAWER("cash_drawer", "💰 Cash Drawer", "کیش ڈراور"),
    MORNING_POSTER("morning_poster", "🌅 Morning Poster", "صبح پوسٹر")
}

@Composable
fun AdminMandiToolsSection(
    viewModel: ScrapViewModel,
    initialTool: AdminMandiToolId = AdminMandiToolId.STEALTH,
    modifier: Modifier = Modifier
) {
    val isUrdu by viewModel.isUrdu.collectAsState()
    var activeTool by remember(initialTool) { mutableStateOf(initialTool) }

    LaunchedEffect(initialTool) {
        activeTool = initialTool
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_mandi_tools_root")
    ) {
        // Horizontal Selector for all 9 Offline Tools
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AdminMandiToolId.entries.forEach { tool ->
                val selected = activeTool == tool
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (selected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { activeTool = tool }
                        .testTag("admin_tool_pill_${tool.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = tool.titleEn,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = tool.titleUr,
                            fontSize = 9.5.sp,
                            color = if (selected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                when (activeTool) {
                    AdminMandiToolId.STEALTH -> StealthMarginToolCard(viewModel = viewModel, isUrdu = isUrdu)
                    AdminMandiToolId.SAMPLE_LOT -> MixedLotSampleToolCard(viewModel = viewModel, isUrdu = isUrdu)
                    AdminMandiToolId.LAPTOP_BUNDLE -> LaptopBundleGraderToolCard(viewModel = viewModel, isUrdu = isUrdu)
                    AdminMandiToolId.KHATA_LEDGER -> CustomerKhataStatementToolCard(viewModel = viewModel, isUrdu = isUrdu)
                    AdminMandiToolId.FRAUD_GUIDE -> ScrapFraudChecklistToolCard(isUrdu = isUrdu)
                    AdminMandiToolId.GOLD_COPPER -> GoldCopperHoldAdvisorToolCard(viewModel = viewModel, isUrdu = isUrdu)
                    AdminMandiToolId.SAFE_MARGIN -> SafeBuyMarginToolCard(viewModel = viewModel, isUrdu = isUrdu)
                    AdminMandiToolId.CASH_DRAWER -> CashDrawerClosingToolCard(viewModel = viewModel, isUrdu = isUrdu)
                    AdminMandiToolId.MORNING_POSTER -> MorningMandiPosterToolCard(viewModel = viewModel, isUrdu = isUrdu)
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun StealthMarginToolCard(
    viewModel: ScrapViewModel,
    isUrdu: Boolean
) {
    val context = LocalContext.current
    val isStealthEnabled by viewModel.isStealthModeEnabled.collectAsState()
    val marginPercent by viewModel.stealthMarginPercent.collectAsState()
    val allRates by viewModel.allRates.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val cityRates = remember(allRates, selectedCity) { ScrapRepository.getRatesForCity(selectedCity) }

    val sample128 = cityRates.firstOrNull { it.id == "rate_emcp_128g" }?.pricePkr ?: 5700.0
    val sampleLap = cityRates.firstOrNull { it.id == "rate_comp_laptop_green" }?.pricePkr ?: 9000.0
    val offer128 = AdminMandiToolsEngine.applyStealthBuyPrice(sample128, marginPercent)
    val offerLap = AdminMandiToolsEngine.applyStealthBuyPrice(sampleLap, marginPercent)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isStealthEnabled) GoldAccentDark else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stealth_tool_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = EmeraldPrimary)
                    Column {
                        Text(
                            text = if (isUrdu) "گاہک موڈ (خفیہ خریداری ریٹ)" else "Gahak-Proof Stealth Buy Mode",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "100% Offline • Hides true Mandi rate & shows offer rate",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = isStealthEnabled,
                    onCheckedChange = {
                        viewModel.setStealthModeEnabled(it, context)
                        Toast.makeText(
                            context,
                            if (it) "Stealth Buy Mode ON (-${marginPercent.roundToInt()}%)" else "Real Mandi Rates Restored",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = EmeraldPrimary),
                    modifier = Modifier.testTag("stealth_mode_switch")
                )
            }

            Text(
                text = if (isUrdu) "اپنا منافع / کٹوتی مارجن منتخب کریں:" else "Secret Buying Margin (% below real Mandi rate):",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(5.0, 10.0, 12.0, 15.0, 20.0).forEach { pct ->
                    val selected = marginPercent.roundToInt() == pct.roundToInt()
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.setStealthMarginPercent(pct, context) },
                        label = { Text("-${pct.toInt()}%", fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.16f),
                            selectedLabelColor = EmeraldPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("stealth_margin_pct_${pct.toInt()}")
                    )
                }
            }

            Surface(
                color = GoldContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Live Comparison Preview (${selectedCity.cityName}):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccentDark
                    )
                    Text(
                        text = "• 128GB eMCP: Real Rs. ${sample128.toInt()} → Gahak Sees Rs. ${offer128.toInt()}",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "• Laptop Green IC: Real Rs. ${sampleLap.toInt()} → Gahak Sees Rs. ${offerLap.toInt()}",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun MixedLotSampleToolCard(
    viewModel: ScrapViewModel,
    isUrdu: Boolean
) {
    val context = LocalContext.current
    val allRates by viewModel.allRates.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val cityRates = remember(allRates, selectedCity) { ScrapRepository.getRatesForCity(selectedCity) }

    val counts = remember {
        mutableStateMapOf(
            "emcp_128" to 2,
            "emcp_64" to 3,
            "ufs_128" to 2,
            "emcp_32" to 2,
            "nokia_std" to 1,
            "china_keypad" to 0
        )
    }
    var fullLotInput by remember { mutableStateOf("200") }
    var damageDedInput by remember { mutableStateOf("5") }
    var targetMarginInput by remember { mutableStateOf("12") }

    val result = remember(
        counts.toMap(),
        fullLotInput,
        damageDedInput,
        targetMarginInput,
        cityRates
    ) {
        AdminMandiToolsEngine.calculateMixedLotFromSample(
            countsByGradeId = counts.toMap(),
            fullLotQuantity = fullLotInput.toIntOrNull() ?: 0,
            damageDeductionPercent = damageDedInput.toDoubleOrNull() ?: 0.0,
            targetProfitMarginPercent = targetMarginInput.toDoubleOrNull() ?: 12.0,
            cityRates = cityRates
        )
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sample_lot_tool_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (isUrdu) "📦 بوری / مکس لاٹ سیمپل اندازہ" else "📦 Mixed Lot / Bori Sample Estimator",
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Check 10–20 sample boards from a sack & compute maximum safe bid for the full lot.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AdminMandiToolsEngine.sampleGrades.forEach { spec ->
                val count = counts[spec.id] ?: 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(spec.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        if (isUrdu) Text(spec.urduTitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { counts[spec.id] = (count - 1).coerceAtLeast(0) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Text("−", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "$count",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = { counts[spec.id] = (count + 1).coerceAtMost(999) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fullLotInput,
                    onValueChange = { if (it.length <= 5) fullLotInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Full Lot Boards", fontSize = 10.5.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = damageDedInput,
                    onValueChange = { if (it.length <= 2) damageDedInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Ded %", fontSize = 10.5.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
                OutlinedTextField(
                    value = targetMarginInput,
                    onValueChange = { if (it.length <= 2) targetMarginInput = it.filter { c -> c.isDigit() } },
                    label = { Text("Margin %", fontSize = 10.5.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Sample Avg: Rs. ${"%,d".format(result.averagePerUnitPkr.roundToInt())} / board (${result.sampleBoardCount} sample boards)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Max Safe Bid (${result.fullLotCount} boards): Rs. ${"%,d".format(result.maxSafeBidPkr.roundToInt())} PKR",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = EmeraldPrimary
                    )
                    Text(
                        text = "Est. Profit Margin: Rs. ${"%,d".format(result.projectedMarginPkr.roundToInt())} PKR",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (result.maxSafeBidPkr > 0.0 && result.fullLotCount > 0) {
                            val perPieceBid = result.maxSafeBidPkr / result.fullLotCount
                            viewModel.addCustomLotItem(
                                name = "Mixed Bori Bid (${result.sampleBoardCount}-sample avg)",
                                unit = "Piece",
                                pricePkr = perPieceBid,
                                quantity = result.fullLotCount.toDouble(),
                                deduction = 0.0
                            )
                            viewModel.setTab(AppTab.CALCULATOR)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("sample_lot_add_btn")
                ) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Bid to Lot", fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = {
                        val msg = "Mixed Lot Sample Estimate (${selectedCity.cityName}):\n" +
                            "• Sample (${result.sampleBoardCount} boards) Avg: Rs. ${result.averagePerUnitPkr.roundToInt()}/pc\n" +
                            "• Full Lot (${result.fullLotCount} boards) Safe Bid: Rs. ${result.maxSafeBidPkr.roundToInt()} PKR\n" +
                            "• Expected Profit: Rs. ${result.projectedMarginPkr.roundToInt()} PKR"
                        viewModel.contactAliMalikWhatsApp(context, msg)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 11.5.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun LaptopBundleGraderToolCard(
    viewModel: ScrapViewModel,
    isUrdu: Boolean
) {
    val context = LocalContext.current
    val allRates by viewModel.allRates.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val cityRates = remember(allRates, selectedCity) { ScrapRepository.getRatesForCity(selectedCity) }

    var greenKg by remember { mutableStateOf("2.0") }
    var noGreenKg by remember { mutableStateOf("1.0") }
    var goldRamPcs by remember { mutableStateOf("5") }
    var ddr4Pcs by remember { mutableStateOf("2") }
    var ssd256Pcs by remember { mutableStateOf("2") }
    var hddKg by remember { mutableStateOf("0.5") }
    var p4CpuKg by remember { mutableStateOf("0.0") }
    var costPaid by remember { mutableStateOf("22000") }

    val result = remember(greenKg, noGreenKg, goldRamPcs, ddr4Pcs, ssd256Pcs, hddKg, p4CpuKg, costPaid, cityRates) {
        AdminMandiToolsEngine.evaluateLaptopBundle(
            input = AdminMandiToolsEngine.LaptopBundleInput(
                greenBoardKg = greenKg.toDoubleOrNull() ?: 0.0,
                noGreenBoardKg = noGreenKg.toDoubleOrNull() ?: 0.0,
                goldenRamPieces = goldRamPcs.toIntOrNull() ?: 0,
                ddr4EightGbPieces = ddr4Pcs.toIntOrNull() ?: 0,
                ssd256Pieces = ssd256Pcs.toIntOrNull() ?: 0,
                hardDiskBoardKg = hddKg.toDoubleOrNull() ?: 0.0,
                p4CpuBoardKg = p4CpuKg.toDoubleOrNull() ?: 0.0,
                purchaseCostPaidPkr = costPaid.toDoubleOrNull() ?: 0.0
            ),
            cityRates = cityRates
        )
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("laptop_bundle_tool_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = if (isUrdu) "💻 لیپ ٹاپ پرزہ بائی پرزہ ویلیو گریڈر" else "💻 Laptop Purza-by-Purza Value Grader",
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Combine Green/No-Green boards, pulled RAM, SSDs & HDD boards at live Mandi rates.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BundleNumberField("Green IC (KG)", greenKg, { greenKg = it }, Modifier.weight(1f))
                BundleNumberField("No Green (KG)", noGreenKg, { noGreenKg = it }, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BundleNumberField("Golden Ram (Pcs)", goldRamPcs, { goldRamPcs = it }, Modifier.weight(1f))
                BundleNumberField("PC4 8GB (Pcs)", ddr4Pcs, { ddr4Pcs = it }, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BundleNumberField("SSD 256GB (Pcs)", ssd256Pcs, { ssd256Pcs = it }, Modifier.weight(1f))
                BundleNumberField("Hard Disk (KG)", hddKg, { hddKg = it }, Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BundleNumberField("P4/CPU Board (KG)", p4CpuKg, { p4CpuKg = it }, Modifier.weight(1f))
                BundleNumberField("Lot Cost Paid (Rs)", costPaid, { costPaid = it }, Modifier.weight(1f))
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Combined Resale Worth: Rs. ${"%,d".format(result.totalResaleValuePkr.roundToInt())} PKR",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = EmeraldPrimary
                    )
                    val profitSign = if (result.netProfitPkr >= 0) "+" else ""
                    Text(
                        text = "Net Profit vs Cost: ${profitSign}Rs. ${"%,d".format(result.netProfitPkr.roundToInt())} PKR",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (result.netProfitPkr >= 0) EmeraldPrimary else MaterialTheme.colorScheme.error
                    )
                }
            }

            Button(
                onClick = {
                    if (result.breakdownLines.isNotEmpty()) {
                        viewModel.addLaptopBundleToLot(result.breakdownLines)
                        Toast.makeText(context, "Added ${result.breakdownLines.size} laptop parts to POS Lot", Toast.LENGTH_SHORT).show()
                        viewModel.setTab(AppTab.CALCULATOR)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("laptop_bundle_add_lot_btn")
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Push All Parts to POS Lot", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun BundleNumberField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val cleaned = raw.filter { it.isDigit() || it == '.' }
            if (cleaned.count { it == '.' } <= 1 && cleaned.length <= 10) onChange(cleaned)
        },
        label = { Text(label, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}
