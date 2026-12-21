package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ScrapRateItem
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.BoardGradeProfile
import com.example.util.BoardHardwareZoneId
import com.example.util.BoardYieldMapCatalog
import com.example.util.InputSanitizer
import kotlin.math.roundToInt

@Composable
fun AdminBoardYieldMapSection(
    viewModel: ScrapViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allRates by viewModel.allRates.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()

    val cityRates = remember(allRates, selectedCity) {
        ScrapRepository.getRatesForCity(selectedCity)
    }

    var selectedProfile by remember { mutableStateOf(BoardGradeProfile.FLAGSHIP_5G_UFS) }
    var selectedZoneId by remember { mutableStateOf(BoardHardwareZoneId.STORAGE_IC) }
    var boardCount by remember { mutableIntStateOf(1) }
    var editingRateItem by remember { mutableStateOf<ScrapRateItem?>(null) }

    val zoneMetrics = remember(selectedZoneId, selectedProfile, cityRates) {
        BoardYieldMapCatalog.resolveZoneMetrics(selectedZoneId, selectedProfile, cityRates)
    }
    val profileYieldSummary = remember(selectedProfile, boardCount, cityRates) {
        BoardYieldMapCatalog.calculateProfileYield(selectedProfile, boardCount, cityRates)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("admin_board_yield_map_root"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hardware Header & Board Grade Profiles
        item(key = "board_header") {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EmeraldPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeveloperBoard,
                                    contentDescription = "Physical Motherboard Map",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isUrdu) "اصل مدر بورڈ ہارڈویئر نقشہ (بغیر AI)" else "REAL PCB HARDWARE YIELD MAP",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isUrdu) {
                                        "بورڈ کے کسی بھی اصل IC حصے پر ٹیپ کر کے آج کا ریٹ اور ریکوری دیکھیں"
                                    } else {
                                        "Tap any physical chip zone on the macro PCB photo for live Mandi rates"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = selectedCity.cityName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BoardGradeProfile.entries.forEach { profile ->
                            val active = profile == selectedProfile
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedProfile = profile }
                                    .testTag("board_profile_${profile.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = if (isUrdu) profile.labelUr else profile.labelEn,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Ref: Rs. ${"%,d".format(profileYieldSummaryPriceHint(profile, cityRates))}/pc",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (active) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f) else EmeraldPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${selectedProfile.subtitleEn} • ${selectedProfile.chipExamples}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Interactive Real Macro PCB Photograph with Calibrated Hotspots
        item(key = "pcb_photo_map") {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isUrdu) "1. اصل بورڈ فوٹو پر IC منتخب کریں" else "1. Real Macro PCB Layout (Tap IC Zone)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "4:3 Workbench Macro",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1200f / 896f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    ) {
                        val boxWidth = maxWidth
                        val boxHeight = maxHeight

                        Image(
                            painter = painterResource(id = R.drawable.img_real_pcb_board_map_1797300809735),
                            contentDescription = "Real smartphone motherboard hardware zone map",
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier.fillMaxSize()
                        )

                        BoardYieldMapCatalog.hardwareZones.forEach { zone ->
                            val isSelected = zone.zoneId == selectedZoneId
                            val zoneWidth = (boxWidth * zone.widthFraction).coerceAtLeast(48.dp)
                            val zoneHeight = (boxHeight * zone.heightFraction).coerceAtLeast(48.dp)
                            val xOffset = (boxWidth * zone.leftFraction).coerceAtMost((boxWidth - zoneWidth).coerceAtLeast(0.dp))
                            val yOffset = (boxHeight * zone.topFraction).coerceAtMost((boxHeight - zoneHeight).coerceAtLeast(0.dp))

                            val accent = when (zone.zoneId) {
                                BoardHardwareZoneId.STORAGE_IC -> EmeraldPrimary
                                BoardHardwareZoneId.GOLD_CONNECTORS -> GoldAccent
                                else -> Color(0xFF38BDF8)
                            }

                            Box(
                                modifier = Modifier
                                    .offset(x = xOffset, y = yOffset)
                                    .size(width = zoneWidth, height = zoneHeight)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) accent.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.14f)
                                    )
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) accent else Color.White.copy(alpha = 0.72f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedZoneId = zone.zoneId }
                                    .testTag("board_zone_${zone.zoneId.id}")
                            ) {
                                Surface(
                                    color = if (isSelected) accent else Color.Black.copy(alpha = 0.74f),
                                    shape = RoundedCornerShape(bottomEnd = 6.dp, topStart = 6.dp),
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Text(
                                        text = zone.shortBadge,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (isSelected && zone.zoneId == BoardHardwareZoneId.GOLD_CONNECTORS) {
                                            Color.Black
                                        } else {
                                            Color.White
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Clip,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Standalone Quick-Tap Zone Pills Strip
        item(key = "zone_pills_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BoardYieldMapCatalog.hardwareZones.forEach { zone ->
                    val active = zone.zoneId == selectedZoneId
                    val resolved = remember(zone.zoneId, selectedProfile, cityRates) {
                        BoardYieldMapCatalog.resolveZoneMetrics(zone.zoneId, selectedProfile, cityRates)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) EmeraldPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (active) EmeraldPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedZoneId = zone.zoneId }
                            .testTag("board_zone_pill_${zone.zoneId.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = zone.shortBadge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (resolved.isPrimaryPayableChip) {
                                    "Rs. ${"%,d".format(resolved.perBoardYieldPkr.roundToInt())}/pc"
                                } else {
                                    "+~Rs. ${resolved.perBoardYieldPkr.roundToInt()}/bd"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (active) Color.White.copy(alpha = 0.9f) else EmeraldPrimary
                            )
                        }
                    }
                }
            }
        }

        // 4. Selected Zone Physical Hardware Inspector + Live Rate Linking
        item(key = "zone_inspector") {
            BoardZoneInspectorCard(
                zoneMetrics = zoneMetrics,
                selectedProfile = selectedProfile,
                selectedCity = selectedCity,
                boardCount = boardCount,
                isUrdu = isUrdu,
                viewModel = viewModel,
                onEditRate = { editingRateItem = it }
            )
        }

        // 5. Whole Stripped Board Batch Yield Card
        item(key = "batch_yield") {
            BoardBatchYieldCard(
                selectedProfile = selectedProfile,
                boardCount = boardCount,
                profileYieldSummary = profileYieldSummary,
                isUrdu = isUrdu,
                viewModel = viewModel,
                onBoardCountChange = { boardCount = it }
            )
        }

        item(key = "bottom_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
    }

    // Inline Live Catalog Rate Editor for Admin
    val activeEdit = editingRateItem
    if (activeEdit != null) {
        var priceText by remember(activeEdit.id) {
            mutableStateOf(activeEdit.pricePkr.roundToInt().toString())
        }
        AlertDialog(
            onDismissRequest = { editingRateItem = null },
            title = {
                Text(
                    text = "Update Live Mandi Rate",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${activeEdit.name} (${activeEdit.unit})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { raw ->
                            priceText = raw.filter { it.isDigit() || it == '.' }
                        },
                        label = { Text("New Base Rate (PKR)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = priceText.toDoubleOrNull()
                        val valid = parsed != null && parsed.isFinite() && parsed >= 1.0 && parsed <= 100_000_000.0
                        if (!valid) {
                            Toast.makeText(context, "Enter a valid rate (>= Rs. 1)", Toast.LENGTH_SHORT).show()
                        } else {
                            val safe = InputSanitizer.safeFiniteDouble(parsed!!, fallback = activeEdit.pricePkr, min = 1.0)
                            val updatedCount = viewModel.bulkUpdateAllRates(context, mapOf(activeEdit.id to safe))
                            if (updatedCount > 0) {
                                Toast.makeText(context, "Updated ${activeEdit.name} to Rs. ${safe.roundToInt()}", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Rate unchanged or Admin login required", Toast.LENGTH_SHORT).show()
                            }
                            editingRateItem = null
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Save Rate")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { editingRateItem = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun profileYieldSummaryPriceHint(
    profile: BoardGradeProfile,
    cityRates: List<ScrapRateItem>
): Int {
    val matched = cityRates.firstOrNull { it.id == profile.primaryStorageRateId }
    return (matched?.pricePkr ?: profile.fallbackStoragePricePkr).roundToInt()
}
