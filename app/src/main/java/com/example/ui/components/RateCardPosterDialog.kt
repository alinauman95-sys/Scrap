package com.example.ui.components

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCode2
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.AppInviteHelper
import com.example.util.PosterFormat
import com.example.util.RateCardImageGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RateCardPosterDialog(
    viewModel: ScrapViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val selectedCity by viewModel.selectedCity.collectAsState()
    val allRates by viewModel.allRates.collectAsState()
    val dealerName by viewModel.dealerName.collectAsState()
    val dealerLocation by viewModel.dealerLocation.collectAsState()
    val announcement by viewModel.announcementText.collectAsState()
    val owner1 by viewModel.dealerOwner1.collectAsState()
    val phone1 by viewModel.dealerPhone1.collectAsState()
    val dealerWhatsapp1 by viewModel.dealerWhatsapp1.collectAsState()
    val owner2 by viewModel.dealerOwner2.collectAsState()
    val phone2 by viewModel.dealerPhone2.collectAsState()
    val owner3 by viewModel.dealerOwner3.collectAsState()
    val phone3 by viewModel.dealerPhone3.collectAsState()
    val remoteReleaseConfig by viewModel.remoteReleaseConfig.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()

    var selectedFormat by remember { mutableStateOf(PosterFormat.WHATSAPP_STATUS) }
    var selectedNoticeTagIdx by remember { mutableIntStateOf(0) }
    var posterBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSharing by remember { mutableStateOf(false) }
    var isSavingGallery by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val noticePresets = remember(announcement, isUrdu) {
        listOf(
            (if (isUrdu) "ڈیفالٹ اعلان" else "Default") to announcement,
            (if (isUrdu) "📈 ریٹس تیز" else "📈 Rates Up") to "Today Market Strong! Sell 5G Boards, eMCP & UFS at Peak Mandi Rates",
            (if (isUrdu) "🔥 فوری خریداری" else "🔥 Urgent Buy") to "Urgent Cash Buying: Dead Mobile Boards, BGA254/221 ICs & Keypad Lots",
            (if (isUrdu) "🚚 بلٹی و کیش" else "🚚 Cargo Open") to "Spot Cash / JazzCash • All Pakistan Biltee & Parcel Lots Accepted"
        )
    }
    val activePosterNotice = noticePresets.getOrNull(selectedNoticeTagIdx)?.second ?: announcement

    val cityRates = remember(allRates, selectedCity) {
        ScrapRepository.getRatesForCity(selectedCity)
    }

    val (appReachUrl, hasDirectUrl) = remember(
        remoteReleaseConfig.updateDownloadUrl,
        dealerName,
        dealerWhatsapp1
    ) {
        AppInviteHelper.resolveAppReachUrl(
            remoteDownloadUrl = remoteReleaseConfig.updateDownloadUrl,
            preferredDealerWa = dealerWhatsapp1,
            shopName = dealerName
        )
    }

    LaunchedEffect(cityRates, selectedCity, dealerName, activePosterNotice, selectedFormat, appReachUrl) {
        val bmp = withContext(Dispatchers.Default) {
            RateCardImageGenerator.generatePosterBitmap(
                rates = cityRates,
                city = selectedCity,
                shopName = dealerName,
                location = dealerLocation,
                announcement = activePosterNotice,
                owner1Name = owner1,
                owner1Phone = phone1,
                owner2Name = owner2,
                owner2Phone = phone2,
                owner3Name = owner3,
                owner3Phone = phone3,
                format = selectedFormat,
                appReachUrl = appReachUrl,
                hasDirectDownloadUrl = hasDirectUrl
            )
        }
        posterBitmap = bmp
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isUrdu) "واٹس ایپ سٹیٹس پوسٹر + QR" else "WhatsApp Status Poster + QR",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${selectedCity.cityName} Mandi • Scannable App QR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Poster Preview")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Format Switcher (9:16 Status vs Group Card)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PosterFormatChip(
                        label = if (isUrdu) "سٹیٹس (9:16)" else "Status (9:16)",
                        selected = selectedFormat == PosterFormat.WHATSAPP_STATUS,
                        onClick = { selectedFormat = PosterFormat.WHATSAPP_STATUS },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("poster_format_status_chip")
                    )
                    PosterFormatChip(
                        label = if (isUrdu) "گروپ کارڈ (12)" else "Group Card (12)",
                        selected = selectedFormat == PosterFormat.COMPACT_CARD,
                        onClick = { selectedFormat = PosterFormat.COMPACT_CARD },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("poster_format_compact_chip")
                    )
                }

                // 1-Tap Notice Highlight Presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    noticePresets.forEachIndexed { idx, (label, _) ->
                        PosterFormatChip(
                            label = label,
                            selected = selectedNoticeTagIdx == idx,
                            onClick = { selectedNoticeTagIdx = idx },
                            modifier = Modifier.testTag("poster_notice_preset_$idx")
                        )
                    }
                }

                val bmp = posterBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Daily Mandi Rate Card Poster Preview",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                            .testTag("rate_card_poster_preview")
                    )
                } else {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isUrdu) "ریٹ کارڈ + QR تیار ہو رہا ہے..." else "Rendering Poster + Scannable QR...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    color = EmeraldPrimary.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode2,
                            contentDescription = "App QR Link",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (hasDirectUrl) {
                                if (isUrdu) "پوسٹر کے QR کوڈ میں براہِ راست ایپ ڈاؤن لوڈ لنک شامل ہے۔"
                                else "QR code embeds your direct Play Store / APK download link."
                            } else {
                                if (isUrdu) "QR کوڈ سکین کرنے سے کسٹمر واٹس ایپ سے ایپ لنک لے سکے گا۔"
                                else "QR code lets new dealers request your App APK & rates in 1 tap."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val bmp = posterBitmap ?: return@OutlinedButton
                            if (isSavingGallery) return@OutlinedButton
                            isSavingGallery = true
                            coroutineScope.launch {
                                val saved = withContext(Dispatchers.IO) {
                                    RateCardImageGenerator.savePosterToGallery(
                                        context.applicationContext,
                                        bmp,
                                        selectedCity
                                    )
                                }
                                isSavingGallery = false
                                Toast.makeText(
                                    context,
                                    if (saved) {
                                        if (isUrdu) "پوسٹر گیلری میں سیو ہو گیا!" else "Poster saved to Gallery!"
                                    } else {
                                        if (isUrdu) "سیو نہیں ہو سکا، شیئر بٹن استعمال کریں" else "Could not save; use Share button."
                                    },
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        enabled = posterBitmap != null && !isSavingGallery,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(48.dp)
                            .testTag("save_poster_gallery_button")
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isUrdu) "سیو کریں" else "Save PNG", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val bmp = posterBitmap ?: return@Button
                            if (isSharing) return@Button
                            isSharing = true
                            coroutineScope.launch {
                                try {
                                    val cachedFile = withContext(Dispatchers.IO) {
                                        RateCardImageGenerator.writePosterCacheFile(context.applicationContext, bmp, selectedCity)
                                    }
                                    RateCardImageGenerator.launchPosterShareChooser(
                                        context = context,
                                        file = cachedFile,
                                        city = selectedCity,
                                        appReachUrl = appReachUrl
                                    )
                                } finally {
                                    isSharing = false
                                }
                            }
                        },
                        enabled = posterBitmap != null && !isSharing,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("share_poster_whatsapp_button")
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isUrdu) "پوسٹر شیئر" else "Share Poster",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        viewModel.shareAppInvite(context, preferWhatsApp = true)
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("share_app_link_from_poster_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isUrdu) "صرف ایپ لنک اور دعوت نامہ واٹس ایپ کریں" else "Share App Invite & Link on WhatsApp",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }
            }
        }
    )
}

@Composable
private fun PosterFormatChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (selected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
