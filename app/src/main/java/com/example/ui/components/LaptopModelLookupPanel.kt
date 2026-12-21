package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MandiCity
import com.example.data.model.ScrapRateItem
import com.example.data.repository.LaptopChipType
import com.example.data.repository.LaptopGreenIcGrade
import com.example.data.repository.LaptopModelCatalog
import com.example.data.repository.ResolvedLaptopModel
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import kotlin.math.roundToInt

@Composable
fun LaptopModelLookupPanel(
    isUrdu: Boolean,
    cityRates: List<ScrapRateItem>,
    selectedCity: MandiCity,
    onDecodePartNumber: (String) -> Unit,
    onAddBoardRateToLot: (ResolvedLaptopModel) -> Unit,
    onSendWhatsApp: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var selectedChipType by remember { mutableStateOf(LaptopChipType.ALL) }
    var selectedBrand by remember { mutableStateOf("All Brands") }
    var selectedGreenGrade by remember { mutableStateOf(LaptopGreenIcGrade.ALL) }

    val models = remember(selectedChipType, selectedBrand, selectedGreenGrade, query, cityRates) {
        LaptopModelCatalog.searchModels(
            chipType = selectedChipType,
            brand = selectedBrand,
            greenGrade = selectedGreenGrade,
            query = query,
            cityRates = cityRates
        )
    }

    val greenRatePkr = remember(cityRates) {
        cityRates.firstOrNull { it.id == LaptopGreenIcGrade.GREEN_IC.catalogRateId }?.pricePkr
            ?: LaptopGreenIcGrade.GREEN_IC.fallbackPricePerKgPkr
    }
    val nonGreenRatePkr = remember(cityRates) {
        cityRates.firstOrNull { it.id == LaptopGreenIcGrade.WITHOUT_GREEN_IC.catalogRateId }?.pricePkr
            ?: LaptopGreenIcGrade.WITHOUT_GREEN_IC.fallbackPricePerKgPkr
    }
    val intelCountTotal = remember {
        LaptopModelCatalog.models.count { it.chipType == LaptopChipType.INTEL }
    }
    val nonIntelCountTotal = remember {
        LaptopModelCatalog.models.count { it.chipType == LaptopChipType.NON_INTEL }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("laptop_model_lookup_panel")
    ) {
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
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            text = if (isUrdu) {
                                "پرانا یا نیا ماڈل لکھیں (e.g. D630, T60, CQ40, C655D, 840 G5, M1)..."
                            } else {
                                "Search Old/New Model or CPU (D630, T60, CQ40, C655D, Ryzen, M1)..."
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Laptop Model",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { query = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        focusedIndicatorColor = EmeraldPrimary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("laptop_model_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Primary Intel vs Non-Intel ("Bgair Intel") Toggle Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LaptopChipType.entries.forEach { chipFilter ->
                        val active = selectedChipType == chipFilter
                        val countHint = when (chipFilter) {
                            LaptopChipType.ALL -> LaptopModelCatalog.models.size
                            LaptopChipType.INTEL -> intelCountTotal
                            LaptopChipType.NON_INTEL -> nonIntelCountTotal
                        }
                        val activeColor = if (chipFilter == LaptopChipType.NON_INTEL) {
                            Color(0xFFB45309)
                        } else {
                            EmeraldPrimary
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) activeColor else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (active) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedChipType = chipFilter }
                                .testTag("laptop_chip_filter_${chipFilter.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = if (isUrdu) chipFilter.labelUr else chipFilter.labelEn,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$countHint models",
                                    fontSize = 9.5.sp,
                                    color = if (active) Color.White.copy(alpha = 0.88f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Secondary Green IC Grade Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LaptopGreenIcGrade.entries.forEach { grade ->
                        val active = selectedGreenGrade == grade
                        val label = when (grade) {
                            LaptopGreenIcGrade.ALL -> if (isUrdu) grade.labelUr else grade.labelEn
                            LaptopGreenIcGrade.GREEN_IC -> "Green IC • Rs. ${"%,d".format(greenRatePkr.roundToInt())}/KG"
                            LaptopGreenIcGrade.WITHOUT_GREEN_IC -> "No Green • Rs. ${"%,d".format(nonGreenRatePkr.roundToInt())}/KG"
                        }
                        FilterChip(
                            selected = active,
                            onClick = { selectedGreenGrade = grade },
                            label = { Text(label, fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary.copy(alpha = 0.14f),
                                selectedLabelColor = EmeraldPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = if (active) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("laptop_grade_filter_${grade.id}")
                        )
                    }
                }

                // Brand Filter Chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(LaptopModelCatalog.brands, key = { it }) { brand ->
                        val isSelected = selectedBrand == brand
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedBrand = brand },
                            label = { Text(brand, fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        }

        // Live Count & Mandi City Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isUrdu) "${models.size} لیپ ٹاپ ماڈلز" else "${models.size} Laptop Models (${selectedCity.cityName})",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (isUrdu) "انٹیل بمقابلہ بغیر انٹیل چپ" else "Intel vs Non-Intel Spec DB",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
        }

        if (models.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isUrdu) {
                        "کوئی لیپ ٹاپ ماڈل نہیں ملا — کوئی دوسرا نام یا برانڈ منتخب کریں۔"
                    } else {
                        "No matching laptop models found for this filter."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.5.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
                    .testTag("laptop_models_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(models, key = { it.entry.id }) { resolved ->
                    LaptopModelCard(
                        resolved = resolved,
                        isUrdu = isUrdu,
                        onDecode = { onDecodePartNumber(resolved.entry.decodePartNumber) },
                        onAddToLot = { onAddBoardRateToLot(resolved) },
                        onWhatsApp = {
                            val e = resolved.entry
                            val chipLabel = if (e.chipType == LaptopChipType.INTEL) {
                                "Intel Chip"
                            } else {
                                "Bgair Intel Chip (Non-Intel)"
                            }
                            val msg = "Salam Ali Malik bhai,\n\n*${e.modelName}* Laptop Board Check:\n" +
                                "• Category: *$chipLabel*\n" +
                                "• CPU: ${e.cpuPlatform}\n" +
                                "• Chipset/PCH: ${e.chipsetOrPch}\n" +
                                "• Scrap Grade: ${e.greenIcGrade.labelEn} (*Rs. ${"%,d".format(resolved.liveBoardRatePerKgPkr.roundToInt())} / KG*)\n" +
                                "• Internal IC: ${e.decodePartNumber}\n\nPlease confirm purchase rate."
                            onSendWhatsApp(msg)
                        }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }
    }
}

@Composable
private fun LaptopModelCard(
    resolved: ResolvedLaptopModel,
    isUrdu: Boolean,
    onDecode: () -> Unit,
    onAddToLot: () -> Unit,
    onWhatsApp: () -> Unit
) {
    val entry = resolved.entry
    val isIntel = entry.chipType == LaptopChipType.INTEL
    val isGreenBoard = entry.greenIcGrade == LaptopGreenIcGrade.GREEN_IC

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isIntel) EmeraldPrimary.copy(alpha = 0.45f) else GoldAccent.copy(alpha = 0.65f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("laptop_card_${entry.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Laptop,
                            contentDescription = null,
                            tint = if (isIntel) EmeraldPrimary else Color(0xFFB45309),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = entry.modelName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (isIntel) EmeraldPrimary.copy(alpha = 0.14f) else com.example.ui.theme.GoldContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isIntel) {
                                    if (isUrdu) "انٹیل چپ" else "INTEL CHIP"
                                } else {
                                    if (isUrdu) "بغیر انٹیل" else "BGAIR INTEL"
                                },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isIntel) EmeraldPrimary else com.example.ui.theme.GoldAccentDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Surface(
                            color = if (isGreenBoard) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isGreenBoard) "Green IC" else "No Green IC",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isGreenBoard) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Rs. ${"%,d".format(resolved.liveBoardRatePerKgPkr.roundToInt())}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isGreenBoard) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isUrdu) "فی کلو بورڈ ریٹ" else "Board / KG",
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "CPU: ${entry.cpuPlatform}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Board: ${entry.chipsetOrPch}",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "RAM/Storage: ${entry.ramType} • ${entry.storageType}",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(13.dp)
                        )
                        val icPriceSuffix = if (resolved.decodedIcValuePkr > 0.0) {
                            " (Est. Rs. ${"%,d".format(resolved.decodedIcValuePkr.roundToInt())}/pc)"
                        } else {
                            " (BIOS/Ctrl)"
                        }
                        Text(
                            text = "Key IC: ${entry.decodePartNumber}$icPriceSuffix",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = entry.icNote,
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onDecode,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("laptop_decode_${entry.id}")
                ) {
                    Text("Decode IC", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onAddToLot,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("laptop_add_lot_${entry.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Lot (KG)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Button(
                    onClick = onWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
