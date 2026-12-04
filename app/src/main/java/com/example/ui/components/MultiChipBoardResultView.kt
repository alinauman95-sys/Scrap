package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DecodedIcChip
import com.example.data.repository.BoardChipRole
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcScanResult

@Composable
fun MultiChipBoardResultView(
    result: IcScanResult.MultiChipBoard,
    isUrdu: Boolean,
    onAddStorageToLot: (List<DecodedIcChip>) -> Unit,
    onSendWhatsApp: (String) -> Unit,
    onRescan: () -> Unit
) {
    val storageChips = result.chips
        .filter { it.role == BoardChipRole.STORAGE && it.storagePayablePkr > 0.0 }
        .map { it.decodedChip }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .testTag("multi_chip_board_result"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Color(0xFF064E3B),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF10B981))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${result.chips.size} CHIPS DETECTED • STORAGE ONLY RATE",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA7F3D0)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Storage-Only Total Valuation Card
        Surface(
            color = Color(0xFF1E293B),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, Color(0xFF10B981).copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isUrdu) "مکمل بورڈ اسٹوریج ریٹ (صرف میموری)" else "FULL BOARD VALUE (STORAGE ONLY)",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rs. ${"%,.0f".format(result.storageOnlyTotalPkr)} PKR",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = if (result.storageOnlyTotalPkr > 0.0) Color(0xFF34D399) else Color(0xFFFBBF24)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isUrdu) {
                        "موبائل بورڈ صرف اسٹوریج کے حساب سے بکتا ہے — ریم (RAM) کے الگ پیسے نہیں ہوتے۔"
                    } else {
                        "Mobile boards sell strictly by Storage ROM — RAM & CPU carry Rs. 0 separate price."
                    },
                    fontSize = 11.sp,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Individual Chip Breakdown (Storage priced, RAM & CPU Rs. 0)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            result.chips.forEach { item ->
                val chip = item.decodedChip
                val isStorage = item.role == BoardChipRole.STORAGE
                val isRam = item.role == BoardChipRole.RAM_ONLY
                val capLabel = IcDecoderEngine.getDisplayCapacityLabel(chip)

                Surface(
                    color = Color(0xFF1E293B),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isStorage) Color(0xFF10B981).copy(alpha = 0.55f) else Color(0xFF334155)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = item.partNumber,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = when {
                                        isStorage -> Color(0xFF059669).copy(alpha = 0.30f)
                                        isRam -> Color(0xFF475569).copy(alpha = 0.45f)
                                        else -> Color(0xFF334155)
                                    }
                                ) {
                                    Text(
                                        text = capLabel,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isStorage) Color(0xFF34D399) else Color(0xFFCBD5E1),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when {
                                    isStorage -> "${chip.manufacturer} • ${chip.chipType}"
                                    isRam -> "${chip.manufacturer} • RAM Only (No Board Extra)"
                                    else -> "${chip.manufacturer} • Board Component"
                                },
                                fontSize = 10.5.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (isStorage) "Rs. ${item.storagePayablePkr.toInt()}" else "Rs. 0",
                                fontSize = if (isStorage) 15.sp else 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isStorage) Color(0xFF34D399) else Color(0xFF94A3B8)
                            )
                            Text(
                                text = if (isStorage) "Storage Rate" else if (isRam) "RAM (No Extra)" else "Info Only",
                                fontSize = 9.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }

        if (storageChips.isEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = Color(0xFF451A03),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Memory,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isUrdu) {
                            "اس اسکین میں صرف RAM/CPU ملا ہے، Storage (eMMC/UFS) آئی سی واضح نہیں ہوئی۔ اسٹوریج چپ کو باکس میں لائیں۔"
                        } else {
                            "Only RAM/CPU detected so far. Frame the Storage IC (eMMC/UFS/eMCP) clearly to get the board price."
                        },
                        fontSize = 11.sp,
                        color = Color(0xFFFDE68A)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (storageChips.isNotEmpty()) {
            Button(
                onClick = { onAddStorageToLot(storageChips) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("add_board_storage_to_lot_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddShoppingCart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUrdu) {
                        "اسٹوریج لاٹ میں شامل کریں (Rs. ${result.storageOnlyTotalPkr.toInt()})"
                    } else {
                        "Add Storage to Lot (Rs. ${result.storageOnlyTotalPkr.toInt()})"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onRescan,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rescan Board", color = Color(0xFFCBD5E1), fontSize = 12.sp)
            }

            Button(
                onClick = {
                    val lines = result.chips.joinToString("\n") { chip ->
                        val cap = IcDecoderEngine.getDisplayCapacityLabel(chip.decodedChip)
                        if (chip.role == BoardChipRole.STORAGE) {
                            "• *${chip.partNumber}* ($cap Storage) = Rs. ${chip.storagePayablePkr.toInt()}"
                        } else {
                            "• ${chip.partNumber} ($cap — RAM/Info, Rs. 0)"
                        }
                    }
                    val msg = "Salam Ali Malik bhai,\n\nMulti-Chip Board Scan (Storage Rate Only):\n$lines\n\n*Total Board Storage Rate: Rs. ${result.storageOnlyTotalPkr.toInt()} PKR*"
                    onSendWhatsApp(msg)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857))
            ) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("WhatsApp", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
