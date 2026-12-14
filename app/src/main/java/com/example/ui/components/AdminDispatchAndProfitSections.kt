package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.DispatchBiltyRecord
import com.example.data.model.DispatchStatus
import com.example.data.model.ProfitEntryType
import com.example.data.model.ProfitLedgerCalculator
import com.example.data.model.ProfitLedgerEntry
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RateDownRed
import com.example.ui.viewmodel.ScrapViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun AdminDispatchBiltySection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val dispatches by viewModel.dispatches.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()

    var showNewDispatchDialog by remember { mutableStateOf(false) }

    val inTransitCount = remember(dispatches) {
        dispatches.count { it.status == DispatchStatus.IN_TRANSIT || it.status == DispatchStatus.PACKED }
    }
    val totalValue = remember(dispatches) {
        dispatches.sumOf { it.declaredValuePkr }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isUrdu) "بلٹی و پارسل ٹریکر" else "Dispatch & Bilty Tracker",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Active Bags: $inTransitCount | Cargo Value: Rs. ${totalValue.roundToInt()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { showNewDispatchDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_add_dispatch_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isUrdu) "نیا بلٹی ریکارڈ شامل کریں" else "Log New Parcel / Bilty", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (dispatches.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isUrdu) {
                            "ابھی کوئی پارسل یا بلٹی ریکارڈ موجود نہیں۔ لاہور، ملتان یا کراچی بھیجے گئے مال کی بلٹی شامل کریں۔"
                        } else {
                            "No parcel dispatches logged yet. Tap 'Log New Parcel / Bilty' to track outgoing bags and transport adda receipts."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(dispatches, key = { it.id }) { rec ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dispatch_card_${rec.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${rec.lotCode} • ${rec.destinationCity}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Bilty #: ${rec.biltyNumber.ifBlank { "Pending" }} • ${rec.transportAdda.ifBlank { "Adda" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = EmeraldPrimary.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${rec.status.badgeEmoji} ${rec.status.labelEn}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "${rec.bagCount} Bag(s) • ${rec.weightKg} KG • Value Rs. ${rec.declaredValuePkr.roundToInt()}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
                        )
                        if (rec.recipientName.isNotBlank()) {
                            Text(
                                text = "Party: ${rec.recipientName} (${rec.recipientPhone.ifBlank { "N/A" }})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (rec.status != DispatchStatus.SETTLED) {
                                OutlinedButton(
                                    onClick = { viewModel.advanceDispatchStatus(context, rec.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text("Next: ${rec.status.nextStatus().labelEn}", fontSize = 11.sp, maxLines = 1)
                                }
                            }
                            Button(
                                onClick = { viewModel.shareDispatchBiltyWhatsApp(context, rec) },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share Bilty", fontSize = 11.sp, maxLines = 1)
                            }
                            IconButton(
                                onClick = { viewModel.deleteDispatch(context, rec.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Dispatch", tint = RateDownRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewDispatchDialog) {
        var lotCode by remember { mutableStateOf("LOT-" + (System.currentTimeMillis() % 10000)) }
        var biltyNumber by remember { mutableStateOf("") }
        var transportAdda by remember { mutableStateOf("Daewoo / Faisal Movers Cargo") }
        var destinationCity by remember { mutableStateOf("Lahore Hall Road") }
        var recipientName by remember { mutableStateOf("") }
        var recipientPhone by remember { mutableStateOf("") }
        var bagCount by remember { mutableStateOf("2") }
        var weightKg by remember { mutableStateOf("18.5") }
        var valuePkr by remember { mutableStateOf("85000") }

        AlertDialog(
            onDismissRequest = { showNewDispatchDialog = false },
            title = { Text("New Dispatch / Bilty Record", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = lotCode,
                            onValueChange = { lotCode = it },
                            label = { Text("Lot Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = biltyNumber,
                            onValueChange = { biltyNumber = it },
                            label = { Text("Bilty #") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = transportAdda,
                        onValueChange = { transportAdda = it },
                        label = { Text("Transport Adda / Cargo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = destinationCity,
                        onValueChange = { destinationCity = it },
                        label = { Text("Destination City / Market") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = recipientName,
                            onValueChange = { recipientName = it },
                            label = { Text("Receiver Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = recipientPhone,
                            onValueChange = { recipientPhone = it },
                            label = { Text("Phone / WA") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = bagCount,
                            onValueChange = { bagCount = it },
                            label = { Text("Bags") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { weightKg = it },
                            label = { Text("KG") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.9f)
                        )
                        OutlinedTextField(
                            value = valuePkr,
                            onValueChange = { valuePkr = it },
                            label = { Text("Value PKR") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val rec = DispatchBiltyRecord(
                            id = "DSP-" + UUID.randomUUID().toString().take(8).uppercase(),
                            lotCode = lotCode.trim().ifBlank { "LOT-NEW" },
                            biltyNumber = biltyNumber.trim(),
                            transportAdda = transportAdda.trim(),
                            destinationCity = destinationCity.trim().ifBlank { "Lahore" },
                            recipientName = recipientName.trim(),
                            recipientPhone = recipientPhone.trim(),
                            bagCount = (bagCount.toIntOrNull() ?: 1).coerceIn(1, 10_000),
                            weightKg = (weightKg.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0),
                            declaredValuePkr = (valuePkr.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0),
                            status = DispatchStatus.PACKED
                        )
                        viewModel.addOrUpdateDispatch(context, rec)
                        Toast.makeText(context, "Dispatch ${rec.lotCode} saved to cloud!", Toast.LENGTH_SHORT).show()
                        showNewDispatchDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Save Bilty", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewDispatchDialog = false }, modifier = Modifier.height(48.dp)) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun AdminProfitLedgerSection(viewModel: ScrapViewModel) {
    val context = LocalContext.current
    val invoices by viewModel.posInvoices.collectAsState()
    val entries by viewModel.profitEntries.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()

    val summary = remember(invoices, entries) {
        ProfitLedgerCalculator.computeSummary(invoices, entries)
    }

    var showAddEntryDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (summary.netProfitPkr >= 0) EmeraldPrimary.copy(alpha = 0.12f) else RateDownRed.copy(alpha = 0.12f)
                ),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (summary.netProfitPkr >= 0) EmeraldPrimary else RateDownRed
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = if (summary.netProfitPkr >= 0) EmeraldPrimary else RateDownRed
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUrdu) "خالص منافع و نقصان (Profit Ledger)" else "NET PURCHASE vs RESALE PROFIT",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Text(
                        text = "Rs. ${summary.netProfitPkr.roundToInt()} PKR",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                        color = if (summary.netProfitPkr >= 0) EmeraldPrimary else RateDownRed
                    )
                    Text(
                        text = "Net Margin: ${"%.1f".format(summary.marginPercent)}% • POS Bills: ${summary.purchaseCount} Buys / ${summary.saleCount} Sales",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricBox(
                    title = "Total Inflow (Resales)",
                    value = "Rs. ${summary.totalInflowPkr.roundToInt()}",
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricBox(
                    title = "Outflow (Buys + Exp)",
                    value = "Rs. ${summary.totalOutflowPkr.roundToInt()}",
                    accent = RateDownRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Button(
                onClick = { showAddEntryDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_profit_entry_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isUrdu) "فروخت یا خرچ درج کریں" else "Log Wholesale Resale / Expense", fontWeight = FontWeight.Bold)
            }
        }

        if (summary.categoryTotals.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Category Breakdown", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        summary.categoryTotals.forEach { (cat, amt) ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Rs. ${amt.roundToInt()}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (amt >= 0) EmeraldPrimary else RateDownRed
                                )
                            }
                        }
                    }
                }
            }
        }

        items(entries, key = { it.id }) { entry ->
            val dateStr = remember(entry.timestamp) {
                SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault()).format(Date(entry.timestamp))
            }
            val isResale = entry.entryType == ProfitEntryType.RESALE
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = "${entry.category} • $dateStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = (if (isResale) "+" else "-") + "Rs. ${entry.amountPkr.roundToInt()}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (isResale) EmeraldPrimary else RateDownRed
                        )
                        IconButton(
                            onClick = { viewModel.deleteProfitEntry(context, entry.id) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Entry", tint = RateDownRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddEntryDialog) {
        var entryType by remember { mutableStateOf(ProfitEntryType.RESALE) }
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Wholesale Buyer") }
        var amountInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddEntryDialog = false },
            title = { Text("Add Profit Ledger Entry", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = entryType == ProfitEntryType.RESALE,
                            onClick = {
                                entryType = ProfitEntryType.RESALE
                                category = "Wholesale Resale"
                            },
                            label = { Text("💰 Resale Inflow", fontSize = 11.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                        FilterChip(
                            selected = entryType == ProfitEntryType.EXPENSE,
                            onClick = {
                                entryType = ProfitEntryType.EXPENSE
                                category = "Transport / Expense"
                            },
                            label = { Text("🧾 Expense Outflow", fontSize = 11.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Description (e.g. Hall Rd 25kg Board Lot)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        label = { Text("Amount (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull()
                        if (amt == null || !amt.isFinite() || amt <= 0.0 || amt > 1_000_000_000.0) {
                            Toast.makeText(context, "Enter a valid positive PKR amount.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.addProfitEntry(
                                context,
                                ProfitLedgerEntry(
                                    id = "PRF-" + UUID.randomUUID().toString().take(8).uppercase(),
                                    title = title.trim().ifBlank { entryType.labelEn },
                                    category = category.trim().ifBlank { "General" },
                                    entryType = entryType,
                                    amountPkr = amt
                                )
                            )
                            Toast.makeText(context, "Profit entry recorded!", Toast.LENGTH_SHORT).show()
                            showAddEntryDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Save Entry", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddEntryDialog = false }, modifier = Modifier.height(48.dp)) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black), color = accent)
        }
    }
}
