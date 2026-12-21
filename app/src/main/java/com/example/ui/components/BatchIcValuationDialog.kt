package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.repository.IcDecoderEngine
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.BatchIcParsedEntry
import com.example.util.IcBatchParser
import com.example.util.TrayIcScannerHelper
import com.example.util.TrayScanResult
import kotlinx.coroutines.launch

@Composable
fun BatchIcValuationDialog(
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onAddVerifiedToLot: (List<BatchIcParsedEntry>) -> Unit,
    onShareWhatsApp: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var batchInput by remember { mutableStateOf("") }
    var isScanningTray by remember { mutableStateOf(false) }
    var lastTrayScan by remember { mutableStateOf<TrayScanResult?>(null) }
    val summary = remember(batchInput) { IcBatchParser.parseAndValuate(batchInput) }
    val verifiedEntries = remember(summary) { summary.entries.filter { it.isVerified && !it.isDiscreteRam } }

    val trayPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isScanningTray = true
        scope.launch {
            val scanResult = TrayIcScannerHelper.scanTrayPhotoUri(context, uri)
            isScanningTray = false
            lastTrayScan = scanResult
            if (scanResult.detectedTextLines.isNotBlank()) {
                batchInput = if (batchInput.isBlank()) {
                    scanResult.detectedTextLines
                } else {
                    "${batchInput.trim()}\n${scanResult.detectedTextLines}"
                }
                Toast.makeText(
                    context,
                    if (isUrdu) "${scanResult.totalMatchedChips} آئی سی مل گئیں!" else "Detected ${scanResult.totalMatchedChips} IC chip(s)!",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    context,
                    if (isUrdu) "تصویر میں کوئی واضح آئی سی کوڈ نہیں ملا" else "No matching IC codes found in tray photo. Try clearer lighting.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .imePadding()
                .testTag("batch_ic_valuation_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.PlaylistAddCheck,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = if (isUrdu) "بیچ آئی سی لسٹ ریٹ" else "Batch IC List Valuator",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isUrdu) "متعدد آئی سی نمبرز اور تعداد ایک ساتھ پیسٹ کریں"
                                else "Paste or type multiple IC codes & quantities",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("batch_ic_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                OutlinedTextField(
                    value = batchInput,
                    onValueChange = { batchInput = it },
                    placeholder = {
                        Text(
                            text = "KMQE60013M x5\nKM8V9001JM 3\nKLMAG1JETD 10",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp
                        )
                    },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("batch_ic_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            trayPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !isScanningTray,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("batch_scan_tray_photo_btn")
                    ) {
                        if (isScanningTray) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isUrdu) "اسکین ہو رہا ہے..." else "Scanning Tray...", fontSize = 11.5.sp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Scan IC tray photo",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUrdu) "ٹرے فوٹو اسکین" else "Scan Tray Photo",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            batchInput = "KMQE60013M x5\nKM8V9001JM 3\nKLMAG1JETD 10"
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("batch_ic_sample_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentPaste,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isUrdu) "نمونہ" else "Sample",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (batchInput.isNotBlank()) {
                        TextButton(
                            onClick = {
                                batchInput = ""
                                lastTrayScan = null
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = if (isUrdu) "صاف" else "Clear",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                lastTrayScan?.takeIf { it.gbBreakdown.isNotEmpty() }?.let { scan ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .testTag("batch_tray_gb_breakdown_row"),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scan.gbBreakdown.forEach { (gb, qty) ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = EmeraldPrimary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${qty}× $gb",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (summary.entries.isNotEmpty()) {
                    // Summary Totals Strip
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldPrimary.copy(alpha = 0.11f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isUrdu) {
                                        "${summary.verifiedCount} تصدیق شدہ • ${summary.totalPieces} پیس"
                                    } else {
                                        "${summary.verifiedCount} Verified • ${summary.totalPieces} pcs"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldPrimary
                                )
                                if (summary.unverifiedCount > 0) {
                                    Text(
                                        text = if (isUrdu) "${summary.unverifiedCount} غیر تصدیق شدہ"
                                        else "${summary.unverifiedCount} unverified skipped from total",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldAccent
                                    )
                                }
                            }
                            Text(
                                text = "Rs. ${"%,.0f".format(summary.totalValuePkr)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = EmeraldPrimary
                            )
                        }
                    }

                    // Parsed Item Breakdown
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(summary.entries) { entry ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (entry.isVerified) MaterialTheme.colorScheme.outlineVariant else GoldAccent.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (entry.isVerified) Icons.Default.CheckCircle else Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = if (entry.isVerified) EmeraldPrimary else GoldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Column {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = entry.rawCode,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = MaterialTheme.colorScheme.surface
                                                ) {
                                                    Text(
                                                        text = "x${entry.quantity}",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EmeraldPrimary,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (entry.isVerified) {
                                                    "${entry.decodedChip.manufacturer} • ${IcDecoderEngine.getDisplayCapacityLabel(entry.decodedChip)}"
                                                } else {
                                                    if (isUrdu) "ڈیٹا بیس میں نہیں ملا" else "Unverified part number"
                                                },
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (entry.isVerified && !entry.isDiscreteRam) {
                                            "Rs. ${"%,.0f".format(entry.lineTotalPkr)}"
                                        } else if (entry.isDiscreteRam) {
                                            "RAM Rs. 0"
                                        } else {
                                            "—"
                                        },
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.isVerified && !entry.isDiscreteRam) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (verifiedEntries.isNotEmpty()) {
                                val msg = buildString {
                                    append("📋 *Batch IC Scrap Lot Quote*\n")
                                    verifiedEntries.forEachIndexed { idx, e ->
                                        val cap = IcDecoderEngine.getDisplayCapacityLabel(e.decodedChip)
                                        append("${idx + 1}. ${e.rawCode} ($cap) x${e.quantity} = Rs. ${e.lineTotalPkr.toInt()}\n")
                                    }
                                    append("\n✅ *Total Estimated: Rs. ${summary.totalValuePkr.toInt()} PKR*")
                                }
                                onShareWhatsApp(msg)
                            }
                        },
                        enabled = verifiedEntries.isNotEmpty(),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            onAddVerifiedToLot(verifiedEntries)
                        },
                        enabled = verifiedEntries.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("batch_add_verified_to_lot_btn")
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUrdu) "لاٹ میں شامل (${verifiedEntries.size})" else "+ Add to Lot (${verifiedEntries.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
