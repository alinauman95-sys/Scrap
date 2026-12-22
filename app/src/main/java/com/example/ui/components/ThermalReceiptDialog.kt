package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PosInvoice
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NeonMint
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.InvoicePdfPrinter
import com.example.util.ThermalReceiptImageGenerator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal fun buildEscPosReceiptText(invoice: PosInvoice, dateStr: String): String {
    val isOfficial = invoice.isOfficialVerified()
    val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
    val shopLocation = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION }
    val o1Name = ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }
    val o1Phone = ScrapRepository.dealerPhone1.value.ifBlank { ScrapRepository.DEALER_PHONE_1 }
    val o2Name = ScrapRepository.dealerOwner2.value.ifBlank { ScrapRepository.DEALER_OWNER_2 }
    val o2Phone = ScrapRepository.dealerPhone2.value.ifBlank { ScrapRepository.DEALER_PHONE_2 }
    val o3Name = ScrapRepository.dealerOwner3.value.ifBlank { ScrapRepository.DEALER_OWNER_3 }
    val o3Phone = ScrapRepository.dealerPhone3.value.ifBlank { ScrapRepository.DEALER_PHONE_3 }
    val sb = StringBuilder()
    sb.append("================================\n")
    if (isOfficial) {
        sb.append("  ${shopName.uppercase(Locale.US).take(28)}\n")
        sb.append("  [VERIFIED OFFICIAL POS BILL]  \n")
    } else {
        sb.append("  ** UNVERIFIED SELF-ESTIMATE **\n")
        sb.append("   NOT AN OFFICIAL DEALER BILL  \n")
    }
    sb.append("  $shopLocation\n")
    sb.append("  $o1Name: $o1Phone\n")
    sb.append("  $o2Name: $o2Phone\n")
    sb.append("  $o3Name: $o3Phone\n")
    sb.append("--------------------------------\n")
    sb.append(if (isOfficial) "BILL NO: ${invoice.invoiceId}\n" else "EST REF: ${invoice.invoiceId}\n")
    if (isOfficial) {
        sb.append("SEAL:    ${invoice.verificationCode()}\n")
    }
    sb.append("DATE:    $dateStr\n")
    sb.append("CUST:    ${invoice.customerName}\n")
    sb.append("PHONE:   ${invoice.customerPhone}\n")
    sb.append("TYPE:    ${invoice.transactionType}\n")
    sb.append("MODE:    ${invoice.paymentStatus}\n")
    sb.append("--------------------------------\n")
    sb.append("ITEM                 QTY   TOTAL\n")
    sb.append("--------------------------------\n")
    invoice.items.forEach { itm ->
        val name = itm.name.take(18).padEnd(18)
        val qty = "${itm.quantity.toInt()}${itm.unit.take(2)}".padStart(5)
        val total = "Rs.${itm.netTotal.toInt()}".padStart(9)
        sb.append("$name $qty $total\n")
    }
    sb.append("--------------------------------\n")
    sb.append("GROSS TOTAL:       Rs. ${invoice.grossTotalPkr.toInt()}\n")
    if (invoice.totalDeductionPkr > 0) {
        sb.append("DEDUCTIONS:       -Rs. ${invoice.totalDeductionPkr.toInt()}\n")
    }
    sb.append("NET PAYABLE:       Rs. ${invoice.netPayablePkr.toInt()}\n")
    sb.append("AMOUNT PAID:       Rs. ${invoice.amountPaidPkr.toInt()}\n")
    if (invoice.balanceDuePkr > 0) {
        sb.append("BILL UDHAAR DUE:   Rs. ${invoice.balanceDuePkr.toInt()}\n")
    }
    if (invoice.previousKhataBalancePkr > 0) {
        sb.append("PREV KHATA DUE:    Rs. ${invoice.previousKhataBalancePkr.toInt()}\n")
    }
    if (invoice.totalKhataBalancePkr > 0) {
        sb.append("TOTAL KHATA DUE:   Rs. ${invoice.totalKhataBalancePkr.toInt()}\n")
    } else if (invoice.previousKhataBalancePkr > 0) {
        sb.append("KHATA STATUS:      ALL CLEAR (Rs. 0)\n")
    }
    sb.append("================================\n")
    if (isOfficial) {
        sb.append("   * SHUKRIYA FOR YOUR SCRAP *  \n")
        sb.append("  Admin Verified Official Bill  \n")
    } else {
        sb.append("  Unverified Customer Estimate  \n")
        sb.append(" Official MLK- Bill Required    \n")
    }
    sb.append("================================\n")
    return sb.toString()
}

@Composable
fun ThermalReceiptDialog(
    invoice: PosInvoice,
    viewModel: ScrapViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val paperBg = Color(0xFFF8FAFC)
    val inkColor = Color(0xFF0F172A)
    val inkMuted = Color(0xFF475569)
    val isOfficial = invoice.isOfficialVerified()

    val dateFormat = SimpleDateFormat("dd-MM-yyyy  hh:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(invoice.timestamp))

    var showImagePreview by remember { mutableStateOf(true) }
    val receiptBitmap = remember(invoice) {
        ThermalReceiptImageGenerator.generateThermalReceiptBitmap(invoice)
    }
    val receiptImageBitmap = remember(receiptBitmap) {
        receiptBitmap.asImageBitmap()
    }

    fun generateEscPosText(): String = buildEscPosReceiptText(invoice, dateStr)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(imageVector = Icons.Default.Print, contentDescription = null, tint = NeonMint)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isOfficial) "58mm Thermal Bill Image" else "Estimate Thermal Image",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.5.sp
                        )
                        Text(
                            text = if (isOfficial) "Seal: ${invoice.verificationCode()} • QR Included" else "Unverified Estimate (${invoice.invoiceId})",
                            fontSize = 10.sp,
                            color = if (isOfficial) EmeraldPrimary else Color(0xFFD97706),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(410.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Toggle Strip: Thermal Image (default) vs Raw ESC/POS Text
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (showImagePreview) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showImagePreview = true }
                            .testTag("thermal_mode_image_tab")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = if (showImagePreview) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Thermal Image (PNG)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showImagePreview) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        color = if (!showImagePreview) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showImagePreview = false }
                            .testTag("thermal_mode_text_tab")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 7.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TextSnippet,
                                contentDescription = null,
                                tint = if (!showImagePreview) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ESC/POS Text",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (!showImagePreview) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Receipt Viewer Container
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (showImagePreview) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .background(Color(0xFFE2E8F0))
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                bitmap = receiptImageBitmap,
                                contentDescription = "58mm Thermal Printer Receipt Image",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(
                                        receiptBitmap.width.toFloat() / receiptBitmap.height.coerceAtLeast(1).toFloat()
                                    )
                                    .clip(RoundedCornerShape(4.dp))
                                    .testTag("thermal_receipt_bitmap_preview")
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(paperBg)
                                .padding(12.dp)
                        ) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isOfficial) "✓ VERIFIED OFFICIAL POS BILL" else "⚠ UNVERIFIED SELF-ESTIMATE",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = if (isOfficial) Color(0xFF047857) else Color(0xFFB45309),
                                        textAlign = TextAlign.Center
                                    )
                                    val shopTitle = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }.uppercase(Locale.US)
                                    val shopLoc = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION }
                                    val p1 = ScrapRepository.dealerPhone1.value.ifBlank { ScrapRepository.DEALER_PHONE_1 }
                                    val p2 = ScrapRepository.dealerPhone2.value.ifBlank { ScrapRepository.DEALER_PHONE_2 }
                                    val p3 = ScrapRepository.dealerPhone3.value.ifBlank { ScrapRepository.DEALER_PHONE_3 }
                                    Text(
                                        text = "★ ${shopTitle.take(28)} ★",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = inkColor,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = shopLoc,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = inkMuted,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Ph: $p1 | $p2 | $p3",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        color = inkMuted,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "--------------------------------",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = inkMuted
                                    )
                                }
                            }

                            item {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            text = if (isOfficial) "BILL: ${invoice.invoiceId}" else "EST: ${invoice.invoiceId}",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = inkColor
                                        )
                                        Text(dateStr, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = inkMuted)
                                    }
                                    if (isOfficial) {
                                        Text("SEAL: ${invoice.verificationCode()}", fontFamily = FontFamily.Monospace, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                                    }
                                    Text("CUST: ${invoice.customerName} (${invoice.customerCity})", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = inkColor)
                                    Text("PHONE: ${invoice.customerPhone}", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = inkMuted)
                                    Text("TYPE: ${invoice.transactionType} [${invoice.paymentStatus}]", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = inkMuted)
                                    Text("--------------------------------", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = inkMuted)
                                }
                            }

                            items(invoice.items) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 1.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.name.take(16),
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = inkColor,
                                        modifier = Modifier.weight(1.4f)
                                    )
                                    Text(
                                        text = "${item.quantity.toInt()} ${item.unit.take(2)}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = inkMuted,
                                        modifier = Modifier.weight(0.7f),
                                        textAlign = TextAlign.End
                                    )
                                    Text(
                                        text = "Rs.${item.netTotal.toInt()}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = inkColor,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.End
                                    )
                                }
                            }

                            item {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text("--------------------------------", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = inkMuted)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("GROSS TOTAL:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = inkMuted)
                                        Text("Rs. ${invoice.grossTotalPkr.toInt()}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = inkColor)
                                    }
                                    if (invoice.totalDeductionPkr > 0) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("DEDUCTIONS:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFFDC2626))
                                            Text("-Rs. ${invoice.totalDeductionPkr.toInt()}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFFDC2626))
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("NET PAYABLE:", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Black, color = inkColor)
                                        Text("Rs. ${invoice.netPayablePkr.toInt()} PKR", fontFamily = FontFamily.Monospace, fontSize = 12.sp, fontWeight = FontWeight.Black, color = inkColor)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("AMOUNT PAID:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = inkMuted)
                                        Text("Rs. ${invoice.amountPaidPkr.toInt()}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = inkColor)
                                    }
                                    if (invoice.balanceDuePkr > 0) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("BILL UDHAAR:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                            Text("Rs. ${invoice.balanceDuePkr.toInt()}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                        }
                                    }
                                    if (invoice.previousKhataBalancePkr > 0) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("PREV KHATA:", fontFamily = FontFamily.Monospace, fontSize = 10.5.sp, color = inkMuted)
                                            Text("Rs. ${invoice.previousKhataBalancePkr.toInt()}", fontFamily = FontFamily.Monospace, fontSize = 10.5.sp, color = inkMuted)
                                        }
                                    }
                                    if (invoice.totalKhataBalancePkr > 0) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("TOTAL KHATA DUE:", fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = Color(0xFFDC2626))
                                            Text("Rs. ${invoice.totalKhataBalancePkr.toInt()}", fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, fontWeight = FontWeight.Black, color = Color(0xFFDC2626))
                                        }
                                    } else if (invoice.previousKhataBalancePkr > 0) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("KHATA STATUS:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                            Text("CLEAR (Rs. 0)", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                        }
                                    }
                                    Text("================================", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = inkMuted)
                                    Text(
                                        text = "* SHUKRIYA FOR YOUR SCRAP TRADE *",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        color = inkMuted,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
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
                // Primary Action: Print / Send Thermal Image (RawBT, Bluetooth Thermal App, WhatsApp Photo)
                Button(
                    onClick = {
                        ThermalReceiptImageGenerator.shareThermalReceiptImage(context, invoice, receiptBitmap)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("thermal_print_share_image_btn")
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Print / Share Thermal Image (PNG)", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Black)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            ThermalReceiptImageGenerator.saveThermalReceiptToGallery(context, invoice, receiptBitmap)
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("thermal_save_gallery_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = "Save Thermal Image to Gallery", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Image", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.shareInvoiceSlipWhatsApp(context, invoice, invoice.customerPhone)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .heightIn(min = 48.dp)
                            .testTag("thermal_whatsapp_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val text = generateEscPosText()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (clipboard != null) {
                                clipboard.setPrimaryClip(ClipData.newPlainText("Thermal Bill", text))
                                Toast.makeText(context, "Thermal Receipt text copied!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("thermal_copy_text_btn")
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Copy", fontSize = 10.5.sp)
                    }

                    OutlinedButton(
                        onClick = { InvoicePdfPrinter.shareInvoicePdf(context, invoice) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("thermal_pdf_share_btn")
                    ) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "Save or Share PDF", modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("PDF", fontSize = 10.5.sp)
                    }

                    OutlinedButton(
                        onClick = { InvoicePdfPrinter.printInvoice(context, invoice) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("thermal_system_print_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Print, contentDescription = "System Print", modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Print A4", fontSize = 10.5.sp)
                    }
                }
            }
        },
        dismissButton = {}
    )
}
