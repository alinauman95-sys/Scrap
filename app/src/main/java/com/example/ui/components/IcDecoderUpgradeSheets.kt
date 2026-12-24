package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcAlertSeverity
import com.example.data.repository.IcCandidateMatch
import com.example.data.repository.IcCatalogManager
import com.example.data.repository.IcDecodeReport
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcDecoderIntelligence
import com.example.data.repository.IcMatchTier
import com.example.data.repository.IcOcrCorrectionStore
import com.example.data.repository.IcSafetyAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RateDownRed
import java.util.Locale

@Composable
fun IcConfidenceAndMetaRow(
    report: IcDecodeReport,
    isUrdu: Boolean,
    modifier: Modifier = Modifier
) {
    val tierColor = when (report.matchTier) {
        IcMatchTier.EXACT_VERIFIED, IcMatchTier.SELF_LEARNED_ALIAS -> EmeraldPrimary
        IcMatchTier.PREFIX_OR_PARTIAL, IcMatchTier.OCR_ALIAS, IcMatchTier.FUZZY_OCR -> GoldAccentDark
        IcMatchTier.ALGORITHMIC_ESTIMATE -> GoldAccent
        IcMatchTier.UNVERIFIED -> RateDownRed
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // #4 Confidence Tier Badge
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = tierColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, tierColor.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("ic_confidence_tier_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = tierColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${if (isUrdu) report.matchTier.labelUr else report.matchTier.labelEn} · ${report.confidencePercent}%",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = tierColor
                    )
                }
            }

            // #3 Date-Code Badge (YYWW -> Month Year)
            val dateInfo = report.dateAndSuffix
            if (dateInfo?.year != null && dateInfo.week != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = ElectricCyan.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("ic_date_code_badge")
                ) {
                    Text(
                        text = "Made: ${dateInfo.monthLabel ?: ""} ${dateInfo.year} (Wk ${dateInfo.week}) · ${if (isUrdu) dateInfo.ageTagUr.orEmpty() else dateInfo.ageTagEn.orEmpty()}",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            // #3 Package Suffix Badge
            if (!dateInfo?.suffixCode.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.testTag("ic_suffix_badge")
                ) {
                    Text(
                        text = "Suffix: -${dateInfo?.suffixCode}",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // #2 Multi-line / PCB Noise Cleaned Indicator
        val cleaned = report.cleanedMarking
        if (cleaned.stitchedMultiLine || cleaned.strippedNoiseTokens.isNotEmpty()) {
            val noisePreview = cleaned.strippedNoiseTokens.take(4).joinToString(", ")
            Text(
                text = if (isUrdu) {
                    "صاف شدہ کوڈ: ${cleaned.cleanedPartNumber}" +
                        (if (noisePreview.isNotBlank()) " (ہٹایا گیا: $noisePreview)" else "")
                } else {
                    "Auto-cleaned: ${cleaned.cleanedPartNumber}" +
                        (if (cleaned.stitchedMultiLine) " · Joined multi-line" else "") +
                        (if (noisePreview.isNotBlank()) " · Stripped: $noisePreview" else "")
                },
                fontSize = 9.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("ic_noise_cleaned_hint")
            )
        }
    }
}

@Composable
fun IcSafetyAlertsBanner(
    alerts: List<IcSafetyAlert>,
    isUrdu: Boolean,
    modifier: Modifier = Modifier
) {
    if (alerts.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ic_safety_alerts_container"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        alerts.take(2).forEach { alert ->
            val accent = when (alert.severity) {
                IcAlertSeverity.CRITICAL -> RateDownRed
                IcAlertSeverity.WARNING -> GoldAccentDark
                IcAlertSeverity.INFO -> ElectricCyan
            }
            val icon = when (alert.severity) {
                IcAlertSeverity.CRITICAL, IcAlertSeverity.WARNING -> Icons.Default.Warning
                IcAlertSeverity.INFO -> Icons.Default.Info
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = accent.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ic_safety_alert_${alert.code.lowercase(Locale.ROOT)}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .padding(top = 1.dp)
                            .size(14.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUrdu) alert.titleUr else alert.titleEn,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        Text(
                            text = if (isUrdu) alert.messageUr else alert.messageEn,
                            fontSize = 9.5.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IcTopCandidatesStrip(
    rawQuery: String,
    candidates: List<IcCandidateMatch>,
    primaryPartNumber: String,
    isAdminMode: Boolean,
    isUrdu: Boolean,
    showRates: Boolean = true,
    onSelectCandidate: (IcCandidateMatch) -> Unit,
    onSaveOcrFix: (misread: String, canonical: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val suggestions = candidates.filterNot {
        it.chip.partNumber.equals(primaryPartNumber, ignoreCase = true)
    }.take(4)
    if (suggestions.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ic_top_candidates_strip"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = if (isUrdu) "کیا آپ کا مطلب یہ آئی سی ہے؟ (قریبی آپشنز):"
            else "Did you mean? (Top matching ICs):",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            suggestions.forEach { cand ->
                val cap = IcDecoderEngine.getDisplayCapacityLabel(cand.chip)
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onSelectCandidate(cand) }
                        .testTag("ic_candidate_chip_${cand.chip.partNumber.lowercase(Locale.ROOT)}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column {
                            Text(
                                text = "${cand.chip.partNumber} · ${cand.confidencePercent}%",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (showRates) "$cap • Rs. ${cand.chip.scrapValuePkr.toInt()}" else cap,
                                fontSize = 9.5.sp,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (isAdminMode && rawQuery.trim().length >= 4) {
                            IconButton(
                                onClick = { onSaveOcrFix(rawQuery, cand.chip.partNumber) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoFixHigh,
                                    contentDescription = "Save OCR Fix",
                                    tint = ElectricCyan,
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

@Composable
fun IcCompareAndCrossRefDialog(
    baseChip: DecodedIcChip,
    crossRefs: List<DecodedIcChip>,
    allChips: List<DecodedIcChip>,
    isUrdu: Boolean,
    showRates: Boolean = true,
    onDismiss: () -> Unit,
    onSelectChipForLookup: (String) -> Unit
) {
    val defaultSecond = remember(baseChip, crossRefs, allChips) {
        crossRefs.firstOrNull()
            ?: allChips.firstOrNull {
                !it.partNumber.equals(baseChip.partNumber, ignoreCase = true) &&
                    !IcDecoderEngine.isDiscreteRamChip(it)
            }
            ?: baseChip
    }
    var selectedChipB by remember(baseChip) { mutableStateOf(defaultSecond) }
    var searchB by remember { mutableStateOf("") }

    val quickPickOptions = remember(searchB, crossRefs, allChips, baseChip) {
        if (searchB.trim().length >= 2) {
            val q = searchB.trim().uppercase(Locale.ROOT)
            allChips.filter {
                !it.partNumber.equals(baseChip.partNumber, ignoreCase = true) &&
                    (it.partNumber.uppercase(Locale.ROOT).contains(q) ||
                        it.manufacturer.uppercase(Locale.ROOT).contains(q) ||
                        it.romCapacity.uppercase(Locale.ROOT).contains(q))
            }.take(6)
        } else {
            crossRefs.ifEmpty {
                allChips.filterNot { it.partNumber.equals(baseChip.partNumber, ignoreCase = true) }.take(5)
            }
        }
    }

    val summary = remember(baseChip, selectedChipB) {
        IcDecoderIntelligence.compareChips(baseChip, selectedChipB)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp)
                .testTag("ic_compare_dialog_body")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = EmeraldPrimary)
                    Text(
                        text = if (isUrdu) "چپ موازنہ اور متبادل چپس" else "Chip Compare & Cross-Reference",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                // Comparison Table
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CompareRow("Part #", baseChip.partNumber, selectedChipB.partNumber, bold = true)
                        CompareRow("Brand", baseChip.manufacturer.take(14), selectedChipB.manufacturer.take(14))
                        CompareRow("Storage", baseChip.romCapacity, selectedChipB.romCapacity)
                        CompareRow("RAM", baseChip.ramCapacity.take(14), selectedChipB.ramCapacity.take(14))
                        CompareRow("Package", baseChip.bgaPackage, selectedChipB.bgaPackage)
                        CompareRow("Family", baseChip.chipType.take(14), selectedChipB.chipType.take(14))
                        if (showRates) {
                            CompareRow(
                                "Live Rate",
                                "Rs. ${baseChip.scrapValuePkr.toInt()}",
                                "Rs. ${selectedChipB.scrapValuePkr.toInt()}",
                                bold = true,
                                highlightColor = EmeraldPrimary
                            )
                        }
                    }
                }

                // Verdict Banner
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isUrdu) summary.verdictUr else summary.verdictEn,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                        val compatText = when {
                            summary.samePackage && summary.sameFamily ->
                                if (isUrdu) "✓ پیکیج اور فیملی ایک جیسی — قریبی متبادل" else "✓ Same package & family — close equivalent"
                            summary.samePackage ->
                                if (isUrdu) "⚠ پیکیج ایک جیسا، اسپیس/فیملی مختلف" else "⚠ Same BGA package, different storage family"
                            else ->
                                if (isUrdu) "ℹ مختلف پیکیج — بورڈ پر فٹ ہونے سے پہلے چیک کریں" else "ℹ Different BGA package — verify pinout before swap"
                        }
                        Text(
                            text = compatText,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider()

                OutlinedTextField(
                    value = searchB,
                    onValueChange = { searchB = it },
                    label = {
                        Text(
                            if (isUrdu) "موازنے کے لیے دوسری چپ تلاش کریں" else "Search 2nd IC to compare",
                            fontSize = 11.sp
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ic_compare_search_input")
                )

                Text(
                    text = if (crossRefs.isNotEmpty() && searchB.isBlank()) {
                        if (isUrdu) "دوسرے برانڈز کے متبادل چپس:" else "Compatible Cross-References (Other Brands):"
                    } else {
                        if (isUrdu) "چپ منتخب کریں:" else "Pick a chip to compare:"
                    },
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                quickPickOptions.forEach { option ->
                    val isSelected = option.partNumber.equals(selectedChipB.partNumber, ignoreCase = true)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) EmeraldPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedChipB = option }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = option.partNumber,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${option.manufacturer} • ${option.romCapacity} • ${option.bgaPackage}",
                                    fontSize = 9.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (showRates) {
                                Text(
                                    text = "Rs. ${option.scrapValuePkr.toInt()}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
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
                    TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(if (isUrdu) "بند کریں" else "Close")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSelectChipForLookup(selectedChipB.partNumber)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(if (isUrdu) "دوسری چپ کھولیں" else "Open ${selectedChipB.partNumber.take(10)}", fontSize = 11.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareRow(
    label: String,
    valA: String,
    valB: String,
    bold: Boolean = false,
    highlightColor: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.75f)
        )
        Text(
            text = valA,
            fontSize = 10.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = highlightColor ?: MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.1f)
        )
        Text(
            text = valB,
            fontSize = 10.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = highlightColor ?: MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.1f)
        )
    }
}

@Composable
fun IcAdminOcrAndShardDialog(
    initialMisread: String,
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onCatalogChanged: () -> Unit
) {
    val context = LocalContext.current
    var refreshKey by remember { mutableIntStateOf(0) }
    var misreadInput by remember(initialMisread) { mutableStateOf(initialMisread) }
    var canonicalInput by remember { mutableStateOf("") }
    var importText by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val corrections = remember(refreshKey) { IcOcrCorrectionStore.getAllCorrections() }
    val allChips = remember(refreshKey) { IcDecoderEngine.getAllCatalogChips() }
    val shardSummary = remember(allChips) { IcCatalogManager.getBrandShardSummary(allChips).take(6) }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val maxBytes = 5 * 1024 * 1024
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val buffer = ByteArray(8192)
                    val out = java.io.ByteArrayOutputStream()
                    var total = 0
                    while (true) {
                        val read = stream.read(buffer)
                        if (read <= 0) break
                        total += read
                        if (total > maxBytes) error("File exceeds 5 MB limit")
                        out.write(buffer, 0, read)
                    }
                    out.toString(Charsets.UTF_8.name())
                }.orEmpty()
            }.onSuccess { text ->
                importText = text
                val result = IcCatalogManager.parseAndValidateImport(text)
                if (result.errorMessage != null) {
                    statusMessage = result.errorMessage
                } else {
                    val count = IcDecoderEngine.importCustomChips(context, result.importedChips)
                    statusMessage = "Imported $count ICs (${result.formatDetected}, skipped ${result.skippedCount})."
                    refreshKey++
                    onCatalogChanged()
                }
            }.onFailure {
                statusMessage = "Could not read selected file (max 5 MB)."
            }
        }
    }

    val exportShardLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = IcCatalogManager.exportBrandShardedJson(IcDecoderEngine.getAllCatalogChips())
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
            }.onSuccess {
                Toast.makeText(context, "Brand-sharded IC catalog exported!", Toast.LENGTH_SHORT).show()
                statusMessage = "Exported ${allChips.size} ICs into brand shards JSON."
            }.onFailure {
                statusMessage = "Export failed: ${it.message?.take(60)}"
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 640.dp)
                .testTag("ic_admin_ocr_shard_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, tint = ElectricCyan)
                    Text(
                        text = if (isUrdu) "OCR اصلاح اور JSON کیٹلاگ" else "OCR Corrections & Catalog Shards",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                // Section 1: Self-Learning OCR Correction Memory
                Text(
                    text = if (isUrdu) "1) خودکار OCR اصلاح محفوظ کریں" else "1) Teach OCR Correction (Misread → Real)",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = misreadInput,
                        onValueChange = { misreadInput = it },
                        label = { Text("Misread", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ocr_fix_misread_input")
                    )
                    OutlinedTextField(
                        value = canonicalInput,
                        onValueChange = { canonicalInput = it },
                        label = { Text("Real Part #", fontSize = 10.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ocr_fix_canonical_input")
                    )
                }
                Button(
                    onClick = {
                        val saved = IcOcrCorrectionStore.saveCorrection(context, misreadInput, canonicalInput)
                        if (saved != null) {
                            statusMessage = "Saved: ${saved.misreadCode} → ${saved.canonicalPartNumber}"
                            misreadInput = ""
                            canonicalInput = ""
                            refreshKey++
                            onCatalogChanged()
                        } else {
                            statusMessage = "Enter two different codes (min 3 chars each)."
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_ocr_correction_btn")
                ) {
                    Text(if (isUrdu) "اصلاح محفوظ کریں" else "Save Learned OCR Fix", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                if (corrections.isNotEmpty()) {
                    corrections.take(5).forEach { entry ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${entry.misreadCode} → ${entry.canonicalPartNumber}",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        IcOcrCorrectionStore.removeCorrection(context, entry.misreadCode)
                                        refreshKey++
                                        onCatalogChanged()
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete OCR Fix",
                                        tint = RateDownRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Section 2: Brand JSON Shard Export & JSON/CSV Import
                Text(
                    text = if (isUrdu) "2) برانڈ JSON/CSV امپورٹ اور ایکسپورٹ" else "2) Brand JSON Shards & CSV Import",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
                Text(
                    text = shardSummary.joinToString(" • ") { "${it.first.substringBefore(' ')}: ${it.second}" },
                    fontSize = 9.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    label = { Text("Paste JSON array / shard or CSV rows", fontSize = 10.sp) },
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_import_text_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = {
                            val result = IcCatalogManager.parseAndValidateImport(importText)
                            if (result.errorMessage != null) {
                                statusMessage = result.errorMessage
                            } else {
                                val count = IcDecoderEngine.importCustomChips(context, result.importedChips)
                                statusMessage = "Imported $count ICs (${result.formatDetected}, skipped ${result.skippedCount})."
                                importText = ""
                                refreshKey++
                                onCatalogChanged()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("import_catalog_paste_btn")
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { importFileLauncher.launch(arrayOf("application/json", "text/csv", "text/plain")) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("import_catalog_file_btn")
                    ) {
                        Text("Pick File", fontSize = 11.sp)
                    }
                }

                OutlinedButton(
                    onClick = { exportShardLauncher.launch("malik_ic_brand_shards.json") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("export_brand_shards_btn")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export Brand Shards JSON (${allChips.size} ICs)", fontSize = 11.sp)
                }

                if (!statusMessage.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldPrimary.copy(alpha = 0.12f))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = statusMessage.orEmpty(),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldPrimary
                        )
                    }
                }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("ocr_shard_done_btn")
                    ) {
                        Text(if (isUrdu) "بند کریں" else "Done", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
