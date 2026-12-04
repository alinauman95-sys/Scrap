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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.BoardLotGradingSummary
import com.example.data.model.ScrapCategory
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.RateDownRed
import com.example.ui.viewmodel.ScrapViewModel
import kotlin.math.roundToInt

@Composable
fun BoardLotGraderDialog(
    viewModel: ScrapViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val selectedCity by viewModel.selectedCity.collectAsState()
    val allRates by viewModel.allRates.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()

    val boardRates = remember(allRates, selectedCity) {
        ScrapRepository.getRatesForCity(selectedCity).filter {
            it.category == ScrapCategory.MOBILES ||
                it.name.contains("Board", ignoreCase = true)
        }.ifEmpty { ScrapRepository.getRatesForCity(selectedCity).take(6) }
    }

    var selectedBoardName by remember(boardRates) {
        mutableStateOf(boardRates.firstOrNull()?.name ?: "4G/5G Android Smart Board")
    }
    var baseRateInput by remember(boardRates) {
        mutableStateOf((boardRates.firstOrNull()?.pricePkr ?: 1200.0).roundToInt().toString())
    }
    var freshCount by remember { mutableIntStateOf(10) }
    var strippedCount by remember { mutableIntStateOf(2) }
    var strippedPct by remember { mutableIntStateOf(25) }
    var waterBurntCount by remember { mutableIntStateOf(0) }
    var waterBurntPct by remember { mutableIntStateOf(50) }

    val baseRate = (baseRateInput.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0)
        .coerceAtMost(1_000_000.0)

    val summary = remember(
        selectedBoardName,
        baseRate,
        freshCount,
        strippedCount,
        strippedPct,
        waterBurntCount,
        waterBurntPct
    ) {
        BoardLotGradingSummary(
            boardTypeName = selectedBoardName,
            baseRatePkr = baseRate,
            freshFullCount = freshCount,
            strippedMissingIcCount = strippedCount,
            strippedPayoutPercent = strippedPct,
            waterBurntCount = waterBurntCount,
            waterBurntPayoutPercent = waterBurntPct
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isUrdu) "ڈیڈ بورڈ و کٹوتی گریڈر" else "Dead Board Lot Grader",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isUrdu) "فریش، نکلا آئی سی اور واٹر ڈیمیج الگ گنتی" else "Counter-sort Fresh vs Missing-IC & Damaged Boards",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Grader")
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
                Text(
                    text = "Quick Select Board Type (${selectedCity.cityName}):",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    boardRates.take(8).forEach { item ->
                        FilterChip(
                            selected = selectedBoardName == item.name,
                            onClick = {
                                selectedBoardName = item.name
                                baseRateInput = item.pricePkr.roundToInt().toString()
                            },
                            label = {
                                Text(
                                    text = "${item.name.take(18)} (Rs.${item.pricePkr.roundToInt()})",
                                    fontSize = 11.sp
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = baseRateInput,
                    onValueChange = { baseRateInput = it },
                    label = { Text(if (isUrdu) "فریش بورڈ ریٹ (PKR فی عدد)" else "Fresh Full Board Rate (PKR / Pc)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grader_base_rate_input")
                )

                // Counter 1: Fresh Full Boards
                CounterGradeRow(
                    title = if (isUrdu) "✅ فریش مکمل بورڈ (100%)" else "✅ Fresh Full Boards (100%)",
                    subtitle = "Subtotal: Rs. ${summary.freshValuePkr.roundToInt()}",
                    count = freshCount,
                    accentColor = EmeraldPrimary,
                    tagPrefix = "fresh",
                    onCountChange = { freshCount = it }
                )

                // Counter 2: Missing IC / Stripped Boards
                CounterGradeRow(
                    title = if (isUrdu) "⚠️ خالی / آئی سی نکلا بورڈ ($strippedPct%)" else "⚠️ Stripped / Missing IC ($strippedPct%)",
                    subtitle = "Subtotal: Rs. ${summary.strippedValuePkr.roundToInt()}",
                    count = strippedCount,
                    accentColor = RateDownRed,
                    tagPrefix = "stripped",
                    onCountChange = { strippedCount = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Missing-IC Rate:", style = MaterialTheme.typography.labelSmall)
                    listOf(15, 25, 35, 50).forEach { pct ->
                        FilterChip(
                            selected = strippedPct == pct,
                            onClick = { strippedPct = pct },
                            label = { Text("$pct%", fontSize = 11.sp) }
                        )
                    }
                }

                // Counter 3: Water / Burnt Cut
                CounterGradeRow(
                    title = if (isUrdu) "💧 واٹر ڈیمیج / جلا بورڈ ($waterBurntPct%)" else "💧 Water / Burnt Cut ($waterBurntPct%)",
                    subtitle = "Subtotal: Rs. ${summary.waterBurntValuePkr.roundToInt()}",
                    count = waterBurntCount,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    tagPrefix = "burnt",
                    onCountChange = { waterBurntCount = it }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Water/Burnt Rate:", style = MaterialTheme.typography.labelSmall)
                    listOf(40, 50, 65, 75).forEach { pct ->
                        FilterChip(
                            selected = waterBurntPct == pct,
                            onClick = { waterBurntPct = pct },
                            label = { Text("$pct%", fontSize = 11.sp) }
                        )
                    }
                }

                // Live Grading Payout Card
                Surface(
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Sorted Boards:", style = MaterialTheme.typography.labelMedium)
                            Text("${summary.totalCount} pcs", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Avg Effective Rate:", style = MaterialTheme.typography.labelMedium)
                            Text("Rs. ${summary.effectiveAverageRatePkr.roundToInt()} / Pc", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("NET LOT PAYOUT:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black))
                            Text(
                                text = "Rs. ${summary.netPayablePkr.roundToInt()} PKR",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                color = EmeraldPrimary
                            )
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
                        if (summary.totalCount <= 0 || summary.netPayablePkr <= 0.0) {
                            Toast.makeText(context, "Enter board counts and positive rate first.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.addGradedBoardLot(summary)
                            Toast.makeText(
                                context,
                                "Added ${summary.totalCount} graded boards (Rs. ${summary.netPayablePkr.roundToInt()}) to POS!",
                                Toast.LENGTH_SHORT
                            ).show()
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("grader_add_to_pos_button")
                ) {
                    Icon(imageVector = Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isUrdu) "گریڈ شدہ مال بل میں شامل کریں" else "Add Graded Lot to POS", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = {
                        if (summary.totalCount <= 0 || summary.netPayablePkr <= 0.0) {
                            Toast.makeText(context, "Enter board counts first.", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.shareBoardGradingProofWhatsApp(context, summary)
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("grader_whatsapp_proof_button")
                ) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isUrdu) "واٹس ایپ ثبوت پرچی بھیجیں" else "Send Grading Proof on WhatsApp", color = EmeraldPrimary)
                }
            }
        }
    )
}

@Composable
private fun CounterGradeRow(
    title: String,
    subtitle: String,
    count: Int,
    accentColor: Color,
    tagPrefix: String,
    onCountChange: (Int) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accentColor)
                }
                Text(
                    text = "$count pcs",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(-5, -1, 1, 5, 10).forEach { delta ->
                    OutlinedButton(
                        onClick = { onCountChange((count + delta).coerceIn(0, 100_000)) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("grader_${tagPrefix}_${if (delta > 0) "plus$delta" else "minus${-delta}"}"),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) {
                        Text(
                            text = if (delta > 0) "+$delta" else "$delta",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
