package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PcbMetalGrade
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.GoldContainer
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.AdminMandiToolsEngine
import com.example.util.KhataStatementPrinter
import kotlin.math.roundToInt

@Composable
internal fun CustomerKhataStatementToolCard(
    viewModel: ScrapViewModel,
    isUrdu: Boolean
) {
    val context = LocalContext.current
    val customers by viewModel.customers.collectAsState()
    val posInvoices by viewModel.posInvoices.collectAsState()
    val shopName by viewModel.dealerName.collectAsState()
    val dealerPhone by viewModel.dealerPhone1.collectAsState()

    var selectedCustomerId by remember(customers) {
        mutableStateOf(customers.firstOrNull()?.id ?: "")
    }
    val selectedCustomer = customers.firstOrNull { it.id == selectedCustomerId } ?: customers.firstOrNull()

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("khata_statement_tool_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (isUrdu) "📒 کسٹمر کھاتہ اسٹیٹمنٹ اور یاددہانی" else "📒 Customer Khata Statement & Udhaar PDF",
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = MaterialTheme.colorScheme.primary
            )

            if (customers.isEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isUrdu) {
                            "ابھی کوئی کسٹمر محفوظ نہیں — POS کیلکولیٹر میں گاہک شامل کریں پھر یہاں کھاتہ PDF بنائیں۔"
                        } else {
                            "No saved customers in local Khata yet. Add a party in POS Lot Calculator to generate PDF/WhatsApp ledger statements."
                        },
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    customers.forEach { cust ->
                        val active = selectedCustomer?.id == cust.id
                        FilterChip(
                            selected = active,
                            onClick = { selectedCustomerId = cust.id },
                            label = { Text(cust.name, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary.copy(alpha = 0.14f),
                                selectedLabelColor = EmeraldPrimary
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                if (selectedCustomer != null) {
                    val summary = remember(selectedCustomer, posInvoices) {
                        AdminMandiToolsEngine.buildCustomerKhataSummary(selectedCustomer, posInvoices)
                    }

                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(selectedCustomer.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Text(
                                text = "Bills Found: ${summary.matchingInvoices.size} • Paid: Rs. ${"%,d".format(summary.totalPaidPkr.roundToInt())}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Pending Udhaar: Rs. ${"%,d".format(summary.pendingUdhaarPkr.roundToInt())} PKR",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = GoldAccentDark
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                KhataStatementPrinter.shareKhataPdf(context, summary, shopName, dealerPhone)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("khata_share_pdf_btn")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share PDF", fontSize = 11.5.sp)
                        }
                        Button(
                            onClick = {
                                val msg = AdminMandiToolsEngine.formatKhataWhatsAppReminder(summary, shopName, dealerPhone)
                                if (selectedCustomer.phone.isNotBlank()) {
                                    viewModel.contactCustomWhatsAppNumber(context, selectedCustomer.phone, msg)
                                } else {
                                    viewModel.contactAliMalikWhatsApp(context, msg)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("khata_send_whatsapp_btn")
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp", fontSize = 11.5.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScrapFraudChecklistToolCard(isUrdu: Boolean) {
    var search by remember { mutableStateOf("") }
    val items = remember(search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) AdminMandiToolsEngine.fraudChecklist
        else AdminMandiToolsEngine.fraudChecklist.filter {
            it.title.lowercase().contains(q) ||
                it.urduTitle.contains(q) ||
                it.inspectionTipEn.lowercase().contains(q)
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fraud_checklist_tool_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = EmeraldPrimary)
                Text(
                    text = if (isUrdu) "🔍 فراڈ اور کٹوتی چیک لسٹ" else "🔍 Scrap Quality & Fraud Checklist",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search trap (e.g. Green IC, Water, RAM, iPhone)...", fontSize = 11.5.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("fraud_checklist_search")
            )

            items.forEach { check ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isUrdu) check.urduTitle else check.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = if (check.riskLevel.contains("HIGH")) MaterialTheme.colorScheme.errorContainer else GoldContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (check.suggestedDeductionPct > 0) "Ded -${check.suggestedDeductionPct}%" else check.riskLevel,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (check.riskLevel.contains("HIGH")) MaterialTheme.colorScheme.onErrorContainer else GoldAccentDark,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isUrdu) check.inspectionTipUr else check.inspectionTipEn,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun GoldCopperHoldAdvisorToolCard(
    viewModel: ScrapViewModel,
    isUrdu: Boolean
) {
    val context = LocalContext.current
    val allRates by viewModel.allRates.collectAsState()
    val liveGoldRate = remember(allRates) {
        allRates.firstOrNull { it.id == "rate_other_gold" }?.pricePkr ?: 400_000.0
    }

    var selectedGrade by remember { mutableStateOf(PcbMetalGrade.ALL_GRADES.first()) }
    var weightKgInput by remember { mutableStateOf("10") }
    var goldTolaInput by remember(liveGoldRate) { mutableStateOf(liveGoldRate.toInt().toString()) }
    var copperKgInput by remember {
        mutableStateOf(PreferencesManager.getOfflineCopperRateKg(context).toInt().toString())
    }

    val analysis = remember(selectedGrade, weightKgInput, goldTolaInput, copperKgInput) {
        AdminMandiToolsEngine.analyzeHoldVsSell(
            grade = selectedGrade,
            weightKg = weightKgInput.toDoubleOrNull() ?: 10.0,
            goldRatePerTolaPkr = goldTolaInput.toDoubleOrNull() ?: liveGoldRate,
            copperRatePerKgPkr = copperKgInput.toDoubleOrNull() ?: 2400.0,
            liveBoardBuyRatePerKgPkr = selectedGrade.typicalRatePkrPerKg
        )
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gold_copper_tool_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = if (isUrdu) "🪙 سونا / تانبا ریکوری اور ہولڈ ایڈوائزر" else "🪙 Gold/Copper Hold-vs-Sell Advisor",
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "100% Offline local calculation — compare metal yield vs Mandi board cash.",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PcbMetalGrade.ALL_GRADES.forEach { grade ->
                    val active = selectedGrade == grade
                    FilterChip(
                        selected = active,
                        onClick = { selectedGrade = grade },
                        label = { Text(if (isUrdu) grade.urduName else grade.name, fontSize = 10.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.16f),
                            selectedLabelColor = EmeraldPrimary
                        ),
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightKgInput,
                    onValueChange = { weightKgInput = it.filter { c -> c.isDigit() || c == '.' }.take(8) },
                    label = { Text("Weight (KG)", fontSize = 10.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
                OutlinedTextField(
                    value = goldTolaInput,
                    onValueChange = { goldTolaInput = it.filter { c -> c.isDigit() }.take(8) },
                    label = { Text("Gold / Tola", fontSize = 10.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1.1f)
                )
                OutlinedTextField(
                    value = copperKgInput,
                    onValueChange = {
                        val clean = it.filter { c -> c.isDigit() }.take(6)
                        copperKgInput = clean
                        clean.toDoubleOrNull()?.let { v -> PreferencesManager.setOfflineCopperRateKg(context, v) }
                    },
                    label = { Text("Copper / KG", fontSize = 10.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            val verdictBg = when (analysis.verdict) {
                AdminMandiToolsEngine.HoldSellVerdict.HOLD -> EmeraldPrimary.copy(alpha = 0.14f)
                AdminMandiToolsEngine.HoldSellVerdict.BALANCED -> GoldContainer
                AdminMandiToolsEngine.HoldSellVerdict.SELL_NOW -> MaterialTheme.colorScheme.errorContainer
            }
            val verdictFg = when (analysis.verdict) {
                AdminMandiToolsEngine.HoldSellVerdict.HOLD -> EmeraldPrimary
                AdminMandiToolsEngine.HoldSellVerdict.BALANCED -> GoldAccentDark
                AdminMandiToolsEngine.HoldSellVerdict.SELL_NOW -> MaterialTheme.colorScheme.onErrorContainer
            }

            Surface(
                color = verdictBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isUrdu) analysis.verdict.urduBadge else analysis.verdict.badge,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Black,
                        color = verdictFg
                    )
                    Text(
                        text = "Gold: ${"%.2f".format(analysis.goldGramsRecovered)} g • Copper: ${"%.2f".format(analysis.copperKgRecovered)} KG",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Metal Value: Rs. ${"%,d".format(analysis.metalRecoveryPkr.roundToInt())} vs Cash Cost: Rs. ${"%,d".format(analysis.rawBoardCostPkr.roundToInt())}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isUrdu) analysis.summaryUr else analysis.summaryEn,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
