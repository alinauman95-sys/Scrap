package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

    val dateFormat = SimpleDateFormat("dd-MM-yyyy  hh:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(invoice.timestamp))

    fun generateEscPosText(): String {
        val sb = StringBuilder()
        sb.append("================================\n")
        sb.append("  MALIK MOBILE IC SCRAP DEALERS \n")
        sb.append("   EID GAH ROAD, PAKPATTAN     \n")
        sb.append("  Ali Malik: 0301-4243420       \n")
        sb.append("  Ali Shan:  0305-7377774       \n")
        sb.append("  M. Rizwan: 0309-6990628       \n")
        sb.append("--------------------------------\n")
        sb.append("BILL NO: ${invoice.invoiceId}\n")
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
            sb.append("BALANCE DUE:       Rs. ${invoice.balanceDuePkr.toInt()}\n")
        }
        sb.append("================================\n")
        sb.append("   * SHUKRIYA FOR YOUR SCRAP *  \n")
        sb.append("    Mandi Tested & Approved     \n")
        sb.append("================================\n")
        return sb.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Print, contentDescription = null, tint = NeonMint)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("58mm Thermal Receipt", fontWeight = FontWeight.Black, fontSize = 15.sp)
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
                    .height(410.dp)
            ) {
                // Receipt Paper Container
                Surface(
                    color = paperBg,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "★ MALIK MOBILE IC SCRAP ★",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = inkColor,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = ScrapRepository.DEALER_LOCATION,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    color = inkMuted,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Ph: 0301-4243420 | 0305-7377774 | 0309-6990628",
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
                                    Text("BILL: ${invoice.invoiceId}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = inkColor)
                                    Text(dateStr, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = inkMuted)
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
                                        Text("BALANCE DUE:", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                        Text("Rs. ${invoice.balanceDuePkr.toInt()}", fontFamily = FontFamily.Monospace, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                    }
                                }
                                Text("================================", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = inkMuted)

                                // Barcode representation
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "||| | ||||| || |||| |||||| ||||",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 2.sp,
                                    color = inkColor,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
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
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val text = generateEscPosText()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Thermal Bill", text))
                            Toast.makeText(context, "Thermal Receipt copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("thermal_copy_text_btn")
                    ) {
                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Text", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.shareInvoiceSlipWhatsApp(context, invoice, invoice.customerPhone)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("thermal_whatsapp_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp Slip", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = { InvoicePdfPrinter.shareInvoicePdf(context, invoice) },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("thermal_pdf_share_btn")
                    ) {
                        Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = "Save or Share PDF", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save / Share PDF", fontSize = 11.sp)
                    }

                    Button(
                        onClick = { InvoicePdfPrinter.printInvoice(context, invoice) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("thermal_system_print_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Print, contentDescription = "Print Invoice", tint = Color.Black, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Print Bill", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        dismissButton = {}
    )
}
