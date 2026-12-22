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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PosInvoice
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DailyMandiSummaryDialog(
    invoices: List<PosInvoice>,
    viewModel: ScrapViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val todayDateStr = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())

    val totalTurnoverPkr = invoices.sumOf { it.netPayablePkr }
    val totalCashPaidPkr = invoices.sumOf { it.amountPaidPkr }
    val totalPendingUdhaarPkr = invoices.sumOf { it.balanceDuePkr }
    val totalItemsCount = invoices.sumOf { it.items.size }

    fun generateSummaryText(): String {
        val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
        val shopLocation = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION }
        val o1Name = ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }
        val o1Phone = ScrapRepository.dealerPhone1.value.ifBlank { ScrapRepository.DEALER_PHONE_1 }
        val o2Name = ScrapRepository.dealerOwner2.value.ifBlank { ScrapRepository.DEALER_OWNER_2 }
        val o2Phone = ScrapRepository.dealerPhone2.value.ifBlank { ScrapRepository.DEALER_PHONE_2 }
        val o3Name = ScrapRepository.dealerOwner3.value.ifBlank { ScrapRepository.DEALER_OWNER_3 }
        val o3Phone = ScrapRepository.dealerPhone3.value.ifBlank { ScrapRepository.DEALER_PHONE_3 }
        val sb = StringBuilder()
        sb.append("📊 *${shopName.uppercase(Locale.US)} - DAILY MANDI LEDGER*\n")
        sb.append("📍 *Location:* $shopLocation\n")
        sb.append("📅 *Date:* $todayDateStr\n")
        sb.append("📞 $o1Name: $o1Phone | $o2Name: $o2Phone | $o3Name: $o3Phone\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("📦 *Total Deals Logged:* ${invoices.size}\n")
        sb.append("🏷️ *Total Items/Lots Traded:* $totalItemsCount\n")
        sb.append("💰 *Total Mandi Turnover:* Rs. ${totalTurnoverPkr.toInt()} PKR\n")
        sb.append("💵 *Total Cash Disbursed:* Rs. ${totalCashPaidPkr.toInt()} PKR\n")
        if (totalPendingUdhaarPkr > 0) {
            sb.append("⚠️ *Outstanding Udhaar (کھاتہ ادھار):* Rs. ${totalPendingUdhaarPkr.toInt()} PKR\n")
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("👥 *Recent Customers Today:*\n")
        invoices.take(5).forEachIndexed { index, inv ->
            sb.append("${index + 1}. ${inv.customerName} (${inv.customerCity}) - Rs. ${inv.netPayablePkr.toInt()} [${inv.paymentStatus}]\n")
        }
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("Mandi Daily Closing Verified at $shopLocation.")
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
                    Icon(imageVector = Icons.Default.Assessment, contentDescription = null, tint = GoldAccent)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Daily Mandi Khata", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(todayDateStr, fontSize = 11.sp, color = PureWhite.copy(alpha = 0.6f))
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
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Big Metric Cards Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = NeonMint.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, NeonMint.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Total Turnover", fontSize = 10.sp, color = NeonMint)
                            Text("Rs. ${totalTurnoverPkr.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Black, color = PureWhite)
                            Text("${invoices.size} deals", fontSize = 9.sp, color = PureWhite.copy(alpha = 0.5f))
                        }
                    }

                    Surface(
                        color = if (totalPendingUdhaarPkr > 0) RateDownRed.copy(alpha = 0.1f) else EmeraldPrimary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (totalPendingUdhaarPkr > 0) RateDownRed.copy(alpha = 0.3f) else EmeraldPrimary.copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Balance Due (ادھار)", fontSize = 10.sp, color = if (totalPendingUdhaarPkr > 0) RateDownRed else EmeraldPrimary)
                            Text("Rs. ${totalPendingUdhaarPkr.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Black, color = PureWhite)
                            Text("Pending Khata", fontSize = 9.sp, color = PureWhite.copy(alpha = 0.5f))
                        }
                    }
                }

                Text(
                    text = "Today's Transaction Records (${invoices.size}):",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = PureWhite.copy(alpha = 0.7f)
                )

                if (invoices.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No bills generated today yet.", color = PureWhite.copy(alpha = 0.4f), fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(invoices) { inv ->
                            Surface(
                                color = PureWhite.copy(alpha = 0.04f),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PureWhite.copy(alpha = 0.08f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${inv.customerName} (${inv.customerCity})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "${inv.invoiceId} • ${inv.paymentStatus}",
                                            fontSize = 10.sp,
                                            color = PureWhite.copy(alpha = 0.5f)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Rs. ${inv.netPayablePkr.toInt()}",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = NeonMint
                                        )
                                        if (inv.balanceDuePkr > 0) {
                                            Text(
                                                text = "Udhaar: Rs. ${inv.balanceDuePkr.toInt()}",
                                                fontSize = 9.sp,
                                                color = RateDownRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val text = generateSummaryText()
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        if (clipboard != null) {
                            clipboard.setPrimaryClip(ClipData.newPlainText("Daily Mandi Khata", text))
                            Toast.makeText(context, "Daily Khata copied to clipboard!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy Report", fontSize = 11.sp)
                }

                Button(
                    onClick = {
                        val text = generateSummaryText()
                        viewModel.contactAliMalikWhatsApp(context, text)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Send ${ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {}
    )
}
