package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.MandiUpgradesStore
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RateDownRed
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.VoiceAnnouncer
import java.util.Locale
import kotlin.math.roundToLong

private fun formatPkr(v: Double): String =
    String.format(Locale.US, "%,d", if (v.isFinite()) v.roundToLong() else 0L)

@Composable
fun SafeBuyMarginToolCard(
    viewModel: ScrapViewModel,
    isUrdu: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var resaleInput by remember { mutableStateOf("") }
    var sellerAskInput by remember { mutableStateOf("") }
    var targetPctInput by remember { mutableStateOf("15") }
    var fixedProfitInput by remember { mutableStateOf("") }
    var riskCutInput by remember { mutableStateOf("5") }
    var whisperOnlyEarbuds by remember { mutableStateOf(true) }

    val resale = resaleInput.toDoubleOrNull() ?: 0.0
    val sellerAsk = sellerAskInput.toDoubleOrNull() ?: 0.0
    val targetPct = targetPctInput.toDoubleOrNull() ?: 0.0
    val fixedProfit = fixedProfitInput.toDoubleOrNull() ?: 0.0
    val riskCut = riskCutInput.toDoubleOrNull() ?: 0.0

    val result = remember(resale, targetPct, fixedProfit, riskCut) {
        MandiUpgradesStore.calculateSafeBuyLimit(resale, targetPct, fixedProfit, riskCut)
    }

    val dealStatus = when {
        resale <= 0.0 || sellerAsk <= 0.0 -> null
        sellerAsk <= result.maxSafeBuyPricePkr -> Triple("SAFE BUY", EmeraldPrimary, if (isUrdu) "منافع محفوظ ہے" else "Seller ask is within your safe limit")
        sellerAsk <= (resale - result.effectiveRiskCutPkr) -> Triple("TIGHT MARGIN", GoldAccent, if (isUrdu) "کم منافع — بھاؤ کم کریں" else "Low margin — negotiate lower")
        else -> Triple("LOSS RISK", RateDownRed, if (isUrdu) "نقصان کا خطرہ!" else "Seller ask exceeds safe resale value!")
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("safe_buy_margin_tool_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldPrimary)
                Column {
                    Text(
                        text = if (isUrdu) "خفیہ سیف بائے لمٹ کیلکولیٹر" else "Safe Margin Buy Limit Calculator",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isUrdu) "سودا کرتے وقت اپنا زیادہ سے زیادہ خریداری ریٹ معلوم کریں" else "Calculate your secret maximum safe buying price during counter negotiations",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = resaleInput,
                    onValueChange = { resaleInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(if (isUrdu) "متوقع فروخت (PKR)" else "Expected Resale", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("safe_margin_resale_input")
                )
                OutlinedTextField(
                    value = sellerAskInput,
                    onValueChange = { sellerAskInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(if (isUrdu) "گاہک کی مانگ" else "Seller Ask (Opt)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("10", "15", "20", "25").forEach { pct ->
                    FilterChip(
                        selected = targetPctInput == pct,
                        onClick = { targetPctInput = pct },
                        label = { Text("$pct% Profit", fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = targetPctInput,
                    onValueChange = { targetPctInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(if (isUrdu) "منافع %" else "Profit %", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = fixedProfitInput,
                    onValueChange = { fixedProfitInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(if (isUrdu) "کم از کم Rs." else "Min PKR", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = riskCutInput,
                    onValueChange = { riskCutInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(if (isUrdu) "نمی/رسک %" else "Risk %", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldPrimary.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isUrdu) "زیادہ سے زیادہ محفوظ خریداری ریٹ:" else "MAX SAFE BUY LIMIT",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Text(
                        text = "Rs. ${formatPkr(result.maxSafeBuyPricePkr)}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("safe_margin_max_buy_text")
                    )
                    Text(
                        text = if (isUrdu) {
                            "متوقع منافع: Rs. ${formatPkr(result.projectedProfitPkr)} (${result.marginPercent}%) • رسک کٹ: Rs. ${formatPkr(result.effectiveRiskCutPkr)}"
                        } else {
                            "Target Profit: Rs. ${formatPkr(result.projectedProfitPkr)} (${result.marginPercent}%) • Risk Cut: Rs. ${formatPkr(result.effectiveRiskCutPkr)}"
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            dealStatus?.let { (badge, color, msg) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = color.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(badge, fontSize = 11.sp, fontWeight = FontWeight.Black, color = color)
                        Text(msg, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = whisperOnlyEarbuds,
                    onClick = { whisperOnlyEarbuds = !whisperOnlyEarbuds },
                    label = { Text(if (whisperOnlyEarbuds) "Earbuds Only" else "Speaker OK", fontSize = 11.sp) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
                Button(
                    onClick = {
                        if (result.maxSafeBuyPricePkr <= 0.0) {
                            Toast.makeText(context, "Enter Expected Resale value first", Toast.LENGTH_SHORT).show()
                        } else {
                            VoiceAnnouncer.speakToEarbuds(
                                context = context,
                                text = "Max ${result.maxSafeBuyPricePkr.roundToLong()}",
                                preferUrdu = false,
                                earbudsOnly = whisperOnlyEarbuds,
                                speechRate = 1.0f
                            )
                            Toast.makeText(
                                context,
                                if (whisperOnlyEarbuds) "Whispered to connected earbuds" else "Spoken: Max ${formatPkr(result.maxSafeBuyPricePkr)}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("safe_margin_whisper_btn")
                ) {
                    Icon(Icons.Default.Headset, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isUrdu) "ایئربڈ میں سنیں" else "Whisper Limit", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun CashDrawerClosingToolCard(
    viewModel: ScrapViewModel,
    isUrdu: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val invoices by viewModel.posInvoices.collectAsState()
    val entries by viewModel.cashDrawerEntries.collectAsState()

    var amountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    var entryType by remember { mutableStateOf("EXPENSE") } // OPENING_CASH, EXPENSE, WASOOLI

    val summary = remember(invoices, entries) {
        MandiUpgradesStore.computeDailyCashSummary(invoices, entries)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("cash_drawer_closing_card")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = GoldAccent)
                Column {
                    Text(
                        text = if (isUrdu) "روزانہ کیش ڈراور و کلوزنگ حساب" else "Daily Cash Drawer & Closing Summary",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isUrdu) "آج کے بلز (${summary.billCount})، نقد ادائیگی، وصولی اور اخراجات" else "Today's bills (${summary.billCount}), cash payouts, wasooli & expenses",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    SummaryRow(if (isUrdu) "اوپننگ کیش" else "Opening Cash", "Rs. ${formatPkr(summary.openingCashPkr)}", MaterialTheme.colorScheme.onSurface)
                    SummaryRow(if (isUrdu) "وصولی جمع" else "Wasooli Collected", "+Rs. ${formatPkr(summary.wasooliCollectedPkr)}", EmeraldPrimary)
                    SummaryRow(if (isUrdu) "نقد خریداری" else "Cash Purchases Paid", "-Rs. ${formatPkr(summary.cashPurchasesPaidPkr)}", RateDownRed)
                    SummaryRow(if (isUrdu) "روزمرہ اخراجات" else "Counter Expenses", "-Rs. ${formatPkr(summary.expensesPkr)}", GoldAccent)
                    SummaryRow(if (isUrdu) "آنلائن ٹرانسفر (الگ)" else "Online/Bank Paid", "Rs. ${formatPkr(summary.onlineTransfersPaidPkr)}", MaterialTheme.colorScheme.onSurfaceVariant)
                    SummaryRow(if (isUrdu) "آج کا ادھار" else "Today's Udhaar", "Rs. ${formatPkr(summary.udhaarGivenPkr)}", GoldAccent)
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    SummaryRow(
                        if (isUrdu) "متوقع کلوزنگ کیش" else "Expected Closing Cash",
                        "Rs. ${formatPkr(summary.expectedClosingCashPkr)}",
                        EmeraldPrimary,
                        bold = true
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "OPENING_CASH" to (if (isUrdu) "اوپننگ کیش" else "Opening Cash"),
                    "EXPENSE" to (if (isUrdu) "خرچہ" else "Expense"),
                    "WASOOLI" to (if (isUrdu) "وصولی" else "Wasooli")
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = entryType == key,
                        onClick = { entryType = key },
                        label = { Text(label, fontSize = 11.sp) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text(if (isUrdu) "رقم (PKR)" else "Amount PKR", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text(if (isUrdu) "تفصیل" else "Note", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull()
                        if (amt == null || !amt.isFinite() || amt <= 0.0) {
                            Toast.makeText(context, "Enter a valid amount", Toast.LENGTH_SHORT).show()
                            return@OutlinedButton
                        }
                        viewModel.recordCashDrawerEntry(context, entryType, amt, noteInput.trim())
                        amountInput = ""
                        noteInput = ""
                        Toast.makeText(context, "Cash drawer updated!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("cash_drawer_add_entry_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isUrdu) "اندراج کریں" else "Log Entry", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }

                Button(
                    onClick = { viewModel.shareDailyCashClosingWhatsApp(context, summary) },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("cash_drawer_share_wa_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isUrdu) "کلوزنگ رپورٹ" else "Share Closing", fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (bold) 12.5.sp else 11.5.sp,
            fontWeight = if (bold) FontWeight.Black else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            fontSize = if (bold) 14.sp else 12.sp,
            fontWeight = if (bold) FontWeight.Black else FontWeight.Bold,
            color = valueColor
        )
    }
}
