package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CustomerLoyaltyStatus
import com.example.data.model.LoyaltyTier
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CustomerVipLoyaltyCard(
    loyaltyStatus: CustomerLoyaltyStatus,
    customerName: String,
    isUrdu: Boolean,
    onClaimVipWhatsApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tier = loyaltyStatus.tier
    val accentColor = when (tier) {
        LoyaltyTier.GOLD -> GoldAccent
        LoyaltyTier.SILVER -> Color(0xFF38BDF8)
        LoyaltyTier.STANDARD -> EmeraldPrimary
    }
    val cardGradient = when (tier) {
        LoyaltyTier.GOLD -> Brush.linearGradient(listOf(Color(0xFF281D07), Color(0xFF141E30)))
        LoyaltyTier.SILVER -> Brush.linearGradient(listOf(Color(0xFF0E2239), Color(0xFF131D2D)))
        LoyaltyTier.STANDARD -> Brush.linearGradient(listOf(Color(0xFF0A2921), Color(0xFF111A2C)))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("customer_vip_loyalty_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stars,
                            contentDescription = "Dealer Loyalty Tier",
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "${tier.emoji} ${if (isUrdu) tier.titleUr else tier.titleEn}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                            color = Color.White
                        )
                        Text(
                            text = if (customerName.isNotBlank()) {
                                customerName
                            } else if (isUrdu) {
                                "ملک موبائل آئی سی ریگولر ڈیلر کارڈ"
                            } else {
                                "Malik Mobile IC Seller Rewards"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = if (tier.bonusPercent > 0.0) {
                            "+${tier.bonusPercent}% VIP"
                        } else if (isUrdu) {
                            "ریگولر"
                        } else {
                            "ACTIVE"
                        },
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { loyaltyStatus.progressFraction },
                color = accentColor,
                trackColor = Color.White.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(6.dp))
            )

            val volumeText = String.format(Locale.US, "%,d", loyaltyStatus.currentVolumePkr.roundToInt())
            val nextTier = loyaltyStatus.nextTier
            Text(
                text = if (nextTier != null) {
                    val remainingStr = String.format(Locale.US, "%,d", loyaltyStatus.remainingToNextTierPkr.roundToInt())
                    if (isUrdu) {
                        "کل تجارت/کوٹس: Rs. $volumeText • ${nextTier.emoji} ${nextTier.titleUr} (+${nextTier.bonusPercent}%) کے لیے مزید Rs. $remainingStr"
                    } else {
                        "Volume: Rs. $volumeText PKR • Rs. $remainingStr more to unlock ${nextTier.emoji} ${nextTier.titleEn} (+${nextTier.bonusPercent}%)"
                    }
                } else {
                    if (isUrdu) {
                        "🎉 زیادہ سے زیادہ گولڈ وی آئی پی درجہ حاصل! 0% کٹوتی اور +3.0% اضافی منافع"
                    } else {
                        "🎉 Max Gold VIP Unlocked! 0% Moisture Cut + +3.0% Bonus Payout on Verified Lots"
                    }
                },
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                color = Color(0xFFE2E8F0)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (tier == LoyaltyTier.STANDARD) {
                        if (isUrdu) "کوٹس محفوظ کریں یا تصویر بھیجیں" else "Save quotes or send photo inquiries to level up"
                    } else {
                        if (isUrdu) "0% نمی کٹوتی + ترجیحی کیش" else "0% Deduction • Priority Biltee Cash"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onClaimVipWhatsApp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = if (tier == LoyaltyTier.GOLD) Color(0xFF0F172A) else Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vip_card_claim_whatsapp_button")
                ) {
                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isUrdu) "VIP ریٹ لیں" else "Claim VIP Rate",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
