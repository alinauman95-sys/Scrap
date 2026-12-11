package com.example.ui.components

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PcbMetalGrade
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

@Composable
fun PreciousMetalsCalculator(
    viewModel: ScrapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allRates by ScrapRepository.rates.collectAsState()
    val liveGoldRate = remember(allRates) {
        allRates.firstOrNull { it.id == "rate_other_gold" }?.pricePkr ?: 400000.0
    }
    var selectedGrade by remember { mutableStateOf(PcbMetalGrade.ALL_GRADES.first()) }
    var weightInput by remember { mutableStateOf("") } // in KG (user enters actual lot weight)
    var goldRatePerTolaInput by remember(liveGoldRate) { mutableStateOf(liveGoldRate.toInt().toString()) } // PKR per tola 24K
    var copperRatePerKgInput by remember { mutableStateOf("2400") } // PKR per kg

    val weightKg = (weightInput.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    val goldRatePerTola = goldRatePerTolaInput.toDoubleOrNull() ?: liveGoldRate
    val copperRatePerKg = copperRatePerKgInput.toDoubleOrNull() ?: 2400.0

    // 1 Tola = 11.664 Grams
    val gramsPerTola = 11.664
    val goldRatePerGram = goldRatePerTola / gramsPerTola

    // Yield math
    val totalGoldMg = selectedGrade.goldMgPerKg * weightKg
    val totalGoldGrams = totalGoldMg / 1000.0
    val totalGoldTola = totalGoldGrams / gramsPerTola
    val totalGoldValuePkr = totalGoldGrams * goldRatePerGram

    val totalCopperKg = (selectedGrade.copperPercent / 100.0) * weightKg
    val totalCopperValuePkr = totalCopperKg * copperRatePerKg

    val grossRecoveredValuePkr = totalGoldValuePkr + totalCopperValuePkr
    val typicalRawBoardCostPkr = selectedGrade.typicalRatePkrPerKg * weightKg
    val estimatedRefiningGrossMargin = grossRecoveredValuePkr - typicalRawBoardCostPkr

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Banner Header
        Card(
            colors = CardDefaults.cardColors(containerColor = GlassCardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GlassCardBorder, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = GoldAccent.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Diamond,
                                    contentDescription = null,
                                    tint = GoldAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "GOLD & METAL SCRAP YIELD",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                color = GoldAccent
                            )
                            Text(
                                text = "موبائل و کمپیوٹر مدر بورڈ سونا و تانبا ریکوری",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Surface(
                        color = GoldAccent.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "24K Bullion",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Board Grade Chips Carousel
        Text(
            text = "Select Motherboard Grade (بورڈ کوالٹی منتخب کریں):",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = PureWhite
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(PcbMetalGrade.ALL_GRADES, key = { it.id }) { grade ->
                val isSelected = grade.id == selectedGrade.id
                Surface(
                    color = if (isSelected) GoldAccent.copy(alpha = 0.2f) else PureWhite.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) GoldAccent else PureWhite.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier
                        .clickable { selectedGrade = grade }
                        .testTag("grade_chip_${grade.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(grade.iconEmoji, fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = grade.name,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isSelected) GoldAccent else PureWhite
                            )
                            Text(
                                text = "${grade.goldMgPerKg.toInt()}mg Gold / KG • ~Rs. ${grade.typicalRatePkrPerKg.toInt()}/kg",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (isSelected) PureWhite else PureWhite.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        // Selected Grade Info
        Surface(
            color = PureWhite.copy(alpha = 0.03f),
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "${selectedGrade.iconEmoji} ${selectedGrade.urduName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = CyberCyan
                )
                Text(
                    text = selectedGrade.description,
                    fontSize = 11.sp,
                    color = PureWhite.copy(alpha = 0.6f)
                )
            }
        }

        // Inputs Grid (Weight & Live Bullion Rate)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = weightInput,
                onValueChange = { weightInput = it },
                label = { Text("Scrap Weight (KG)") },
                placeholder = { Text("e.g. 5") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("scrap_weight_input")
            )

            OutlinedTextField(
                value = goldRatePerTolaInput,
                onValueChange = { goldRatePerTolaInput = it },
                label = { Text("Gold / Tola (PKR)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("gold_rate_input")
            )
        }

        // Recovery Output Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Gold Yield Card
            Card(
                colors = CardDefaults.cardColors(containerColor = GoldAccent.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, GoldAccent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ESTIMATED 24K GOLD",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "%.3f Grams".format(totalGoldGrams),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = PureWhite
                    )
                    Text(
                        text = "≈ %.3f Tola".format(totalGoldTola),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = GoldAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Rs. ${totalGoldValuePkr.toInt()} PKR",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NeonMint
                    )
                }
            }

            // Copper Yield Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberCyan.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, CyberCyan.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ESTIMATED COPPER",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CyberCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "%.2f KG Copper".format(totalCopperKg),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                        color = PureWhite
                    )
                    Text(
                        text = "@ Rs. ${copperRatePerKg.toInt()} / KG",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CyberCyan
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Rs. ${totalCopperValuePkr.toInt()} PKR",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NeonMint
                    )
                }
            }
        }

        // Summary Breakdown Box
        Surface(
            color = GlassCardBg,
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassCardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Gross Metal Value:", fontSize = 12.sp, color = PureWhite.copy(alpha = 0.7f))
                    Text("Rs. ${grossRecoveredValuePkr.toInt()} PKR", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mandi Board Cost (${if (weightKg > 0.0) "%.1f".format(weightKg).removeSuffix(".0") else "0"}kg):", fontSize = 12.sp, color = PureWhite.copy(alpha = 0.7f))
                    Text("Rs. ${typicalRawBoardCostPkr.toInt()} PKR", fontSize = 12.sp, color = PureWhite)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Refining Gross Margin:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = NeonMint)
                    Text(
                        text = "${if (estimatedRefiningGrossMargin >= 0) "+" else ""}Rs. ${estimatedRefiningGrossMargin.toInt()} PKR",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = if (estimatedRefiningGrossMargin >= 0) NeonMint else RateDownRed
                    )
                }
            }
        }

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (weightKg <= 0.0) {
                        Toast.makeText(context, "Please enter scrap weight in KG first", Toast.LENGTH_SHORT).show()
                    } else {
                        val weightLabel = "%.2f".format(weightKg).trimEnd('0').trimEnd('.')
                        val itemName = "${selectedGrade.name} ($weightLabel KG Lot)"
                        val ratePerKg = selectedGrade.typicalRatePkrPerKg
                        viewModel.addCustomLotItem(
                            name = itemName,
                            unit = "KG",
                            pricePkr = ratePerKg,
                            quantity = weightKg,
                            deduction = 0.0
                        )
                        Toast.makeText(context, "Added ${weightLabel}kg to POS Lot Ledger!", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .testTag("add_metal_lot_to_pos")
            ) {
                Icon(imageVector = Icons.Default.AddShoppingCart, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add to POS Bill", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = {
                    if (weightKg <= 0.0) {
                        Toast.makeText(context, "Please enter scrap weight in KG first", Toast.LENGTH_SHORT).show()
                    } else {
                        val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
                        val shopLocation = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION }
                        val msg = buildString {
                            append("⚖️ *${shopName.uppercase()} - PRECIOUS METAL YIELD REPORT*\n")
                            append("📍 *Location:* $shopLocation\n")
                            append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
                            append("📦 *Board Grade:* ${selectedGrade.name} (${selectedGrade.urduName})\n")
                            append("⚖️ *Weight:* $weightKg KG\n")
                            append("🥇 *Gold Yield:* %.3f Grams (≈ %.3f Tola 24K)\n".format(totalGoldGrams, totalGoldTola))
                            append("🥉 *Copper Yield:* %.2f KG\n".format(totalCopperKg))
                            append("💰 *Estimated Bullion Value:* Rs. ${grossRecoveredValuePkr.toInt()} PKR\n")
                            append("📊 *Mandi Raw Board Cost:* Rs. ${typicalRawBoardCostPkr.toInt()} PKR\n")
                            append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
                            append("Please confirm quotation for this refining lot at $shopLocation.")
                        }
                        viewModel.contactAliMalikWhatsApp(context, msg)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Send WhatsApp", fontSize = 11.sp)
            }
        }
    }
}
