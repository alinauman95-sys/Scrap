package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restore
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScrapQuoteRecord
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NeonMint
import com.example.ui.theme.RateDownRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Feature #2: Customer Saved Quotes & Khata / Deal History Panel
 * Lets every customer save scrap lots offline, track Pending / Sent to Malik / Sold status,
 * reload quotes back into POS, or resend on WhatsApp.
 */
@Composable
fun SavedQuotesPanel(
    quotes: List<ScrapQuoteRecord>,
    isUrdu: Boolean,
    onLoadIntoPos: (ScrapQuoteRecord) -> Unit,
    onUpdateStatus: (String, String) -> Unit,
    onShareWhatsApp: (ScrapQuoteRecord) -> Unit,
    onDeleteQuote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var statusFilter by remember { mutableStateOf("All") }
    val filteredQuotes = remember(quotes, statusFilter) {
        if (statusFilter == "All") quotes else quotes.filter { it.status == statusFilter }
    }
    val totalValue = remember(filteredQuotes) { filteredQuotes.sumOf { it.totalNetPkr } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("saved_quotes_panel")
    ) {
        // Filter Pills & Combined Summary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("All", "Pending", "Sent to Malik", "Sold").forEach { filter ->
                val isSelected = statusFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { statusFilter = filter },
                    label = { Text(filter, fontSize = 10.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldPrimary.copy(alpha = 0.16f),
                        selectedLabelColor = EmeraldPrimary
                    )
                )
            }
        }

        Surface(
            color = EmeraldPrimary.copy(alpha = 0.08f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUrdu) "محفوظ شدہ سودے: ${filteredQuotes.size}" else "Saved Quotes: ${filteredQuotes.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Rs. ${"%,.0f".format(totalValue)} PKR",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = EmeraldPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredQuotes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(42.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isUrdu) "ابھی کوئی کوٹیشن محفوظ نہیں ہے" else "No Saved Quotes Yet",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isUrdu) {
                            "Scrap POS میں پرزے شامل کر کے 'Save Quote' دبائیں تاکہ آپ کا کھاتہ اور پرانے سودے محفوظ رہیں۔"
                        } else {
                            "Add boards or ICs in Scrap POS and tap 'Save Quote' to keep your deal history offline."
                        },
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredQuotes, key = { it.quoteId }) { quote ->
                    SavedQuoteCard(
                        quote = quote,
                        isUrdu = isUrdu,
                        onLoadIntoPos = { onLoadIntoPos(quote) },
                        onCycleStatus = {
                            val nextStatus = when (quote.status) {
                                "Pending" -> "Sent to Malik"
                                "Sent to Malik" -> "Sold"
                                else -> "Pending"
                            }
                            onUpdateStatus(quote.quoteId, nextStatus)
                        },
                        onShareWhatsApp = { onShareWhatsApp(quote) },
                        onDelete = { onDeleteQuote(quote.quoteId) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(70.dp))
                }
            }
        }
    }
}

@Composable
private fun SavedQuoteCard(
    quote: ScrapQuoteRecord,
    isUrdu: Boolean,
    onLoadIntoPos: () -> Unit,
    onCycleStatus: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(quote.timestamp) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(quote.timestamp))
    }
    val statusColor = when (quote.status) {
        "Sold" -> EmeraldPrimary
        "Sent to Malik" -> CyberCyan
        else -> GoldAccent
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quote.customerName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${quote.quoteId} • ${quote.city} • $dateStr",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable(onClick = onCycleStatus)
                ) {
                    Text(
                        text = if (quote.status == "Sold") "Sold ✅" else "${quote.status} ↻",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            quote.items.take(3).forEach { item ->
                Text(
                    text = "• ${item.name} (${item.quantity} ${item.unit}) = Rs. ${item.netTotal.toInt()}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (quote.items.size > 3) {
                Text(
                    text = "+ ${quote.items.size - 3} more items...",
                    fontSize = 10.sp,
                    color = EmeraldPrimary
                )
            }

            if (quote.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "Note: ${quote.notes}",
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Rs. ${"%,.0f".format(quote.totalNetPkr)} PKR",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = NeonMint
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(
                        onClick = onLoadIntoPos,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isUrdu) "لوڈ" else "Load POS", fontSize = 11.sp)
                    }

                    Button(
                        onClick = onShareWhatsApp,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Quote",
                            tint = RateDownRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
