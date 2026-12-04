package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.data.repository.ScrapRepository
import com.example.util.PdfManualHelper
import com.example.ui.components.BgaBallGridPreview
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent

@Composable
fun GuideScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allRates by ScrapRepository.rates.collectAsState()
    val priceById = remember(allRates) { allRates.associateBy({ it.id }, { it.pricePkr.toInt() }) }
    fun fmtRange(lowId: String, defaultLow: Int, highId: String, defaultHigh: Int): String {
        val lo = priceById[lowId] ?: defaultLow
        val hi = priceById[highId] ?: defaultHigh
        return "Rs. ${"%,d".format(lo)} - Rs. ${"%,d".format(hi)} / pc"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Mobile IC & Scrap Guide",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "BGA Packages, Pinouts & Scrap Grading",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PDF Manual Download & Share Card
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    PdfManualHelper.openOrSharePdf(context)
                }
                .testTag("download_pdf_manual_button")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "PDF Manual",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Complete User Manual (PDF)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "تمام فیچرز، 1,432 آئی سی ڈیٹا بیس اور مکمل استعمال کی پی ڈی ایف گائیڈ کھولیں یا شیئر کریں",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Share",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // BGA Package Comparison Section
        Text(
            text = "1. Mobile BGA Package Types",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(10.dp))

        val bgaPackages = listOf(
            Triple(
                "BGA-254 (uMCP / 3ic LPDDR)",
                "Used on modern 5G and high-end 4G Android boards (e.g. Redmi Note 10/11/12, Samsung A series). Stacks UFS flash with LPDDR4X/LPDDR5 RAM (16GB - 256GB).",
                fmtRange("rate_3ic_16g", 300, "rate_3ic_256g", 4600)
            ),
            Triple(
                "BGA-221 (eMCP Stacked)",
                "Standard 4G smartphone memory chip (Redmi 7/8/9, Oppo A series, Vivo Y series). Stacks eMMC 5.1 flash with LPDDR3/LPDDR4X RAM (4GB - 512GB).",
                fmtRange("rate_emcp_4g", 200, "rate_emcp_512g", 7000)
            ),
            Triple(
                "BGA-153 (2ic eMMC & Discrete UFS)",
                "Used for standalone flash memory without built-in RAM (16GB - 256GB). Found on Android boards, low-cost tablets, and flagships with PoP RAM on CPU.",
                fmtRange("rate_2ic_16g", 300, "rate_2ic_256g", 3700)
            ),
            Triple(
                "Single-Chip Laptop BGA SSD (16x20mm)",
                "Samsung PM971/PM991, SK Hynix BC501/BC711, Kioxia BG4/BG5, WD SN520. High capacity (128GB to 2TB) NVMe storage soldered onto modern ultrabooks.",
                fmtRange("rate_ssd_128g", 800, "rate_ssd_2tb", 10000)
            ),
            Triple(
                "Apple MacBook / iPhone PCIe NAND (BGA-110 & BGA-315)",
                "Apple iPhone boards & Silicon M1/M2/M3 PCIe NVMe flash modules (128GB to 2TB). High purity gold bond wire recovery.",
                fmtRange("rate_iphone", 650, "rate_ssd_2tb", 10000)
            ),
            Triple(
                "BGA-PoP (CPU Processor)",
                "Snapdragon / MediaTek / Apple Bionic processors. High gold wire bond density. Purchased by piece or sorted kilogram weight for precious metal recovery.",
                "Rs. 250 - Rs. 620 / pc"
            )
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            bgaPackages.forEach { (title, desc, price) ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                color = EmeraldPrimary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = price,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Visual BGA Pinout Grid
        Text(
            text = "2. Solder Ball Layout Preview",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BgaBallGridPreview(
                bgaType = "BGA-254 (uMCP)",
                modifier = Modifier.weight(1f)
            )
            BgaBallGridPreview(
                bgaType = "BGA-221 (eMCP)",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Laser Markings Tutorial
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = GoldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "How to Read Chip Laser Etchings",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Most mobile ICs have 3 to 4 lines laser-etched on top of the black epoxy surface. Use a microscope or 10x jeweler lens with angled warm lighting to avoid surface glare:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Line 1: SEC 240  [Manufacturer & Week]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFF94A3B8)
                        )
                        Text(
                            text = "Line 2: KMQE10013M-B318  ⬅ PART NUMBER TO ENTER",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                        Text(
                            text = "Line 3: D9VWV  [Micron FBGA or Lot Code]",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = GoldAccent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Grading and Purity Tips
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tips to Maximize Payout at Malik IC",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                listOf(
                    "Do NOT crack or drill ICs" to "Chips with chipped silicon dies lose 90% of scrap harvesting value.",
                    "Remove shields and frames" to "Motherboards stripped of metal RF cans and camera lenses get full Grade A price without tare deduction.",
                    "Keep battery scrap dry" to "Ensure mobile battery terminals are taped or insulated to prevent short circuits in transit.",
                    "Separate Keypad from Android" to "Keypad boards have different gold thickness and sell by kilogram, whereas Android boards sell by piece."
                ).forEach { (headline, detail) ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = EmeraldPrimary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Column {
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
