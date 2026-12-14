package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.SellerPhotoQuoteHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SellerPhotoQuoteDialog(
    viewModel: ScrapViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val selectedCity by viewModel.selectedCity.collectAsState()
    val allRates by viewModel.allRates.collectAsState()
    val isUrdu by viewModel.isUrdu.collectAsState()
    val loyaltyStatus by viewModel.personalLoyaltyStatus.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    var selectedConditionIdx by remember { mutableIntStateOf(0) }
    var quantityInput by remember { mutableStateOf("10") }
    var sellerName by remember { mutableStateOf(viewModel.getRegisteredCustomerName(context)) }
    var sellerPhone by remember { mutableStateOf(viewModel.getRegisteredCustomerPhone(context)) }
    var notes by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSending by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri
        }
    }

    LaunchedEffect(pickedPhotoUri) {
        val uri = pickedPhotoUri
        if (uri != null) {
            previewBitmap = withContext(Dispatchers.IO) {
                SellerPhotoQuoteHelper.loadPreviewBitmapSafely(context.applicationContext, uri)
            }
        } else if (previewBitmap != null) {
            previewBitmap = null
        }
    }

    val cityRates = remember(allRates, selectedCity) {
        ScrapRepository.getRatesForCity(selectedCity)
    }
    val selectedPreset = SellerPhotoQuoteHelper.lotPresets.getOrElse(selectedPresetIdx) {
        SellerPhotoQuoteHelper.lotPresets.first()
    }
    val selectedCondition = SellerPhotoQuoteHelper.conditionOptions.getOrElse(selectedConditionIdx) {
        SellerPhotoQuoteHelper.conditionOptions.first()
    }
    val parsedQty = quantityInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: 1.0
    val estimate = remember(selectedPreset, parsedQty, selectedCondition, cityRates) {
        SellerPhotoQuoteHelper.computeEstimate(
            preset = selectedPreset,
            quantity = parsedQty,
            conditionMultiplier = selectedCondition.second,
            cityRates = cityRates
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isUrdu) "📸 بورڈ تصویر اور فوری ریٹ کوٹ" else "📸 Sell Board Lot & Photo Quote",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isUrdu) {
                                "${selectedCity.cityName} منڈی ریٹ کے مطابق براہِ راست واٹس ایپ آفر حاصل کریں"
                            } else {
                                "Send photo & instant ${selectedCity.cityName} Mandi estimate on WhatsApp"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close Photo Quote Dialog")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                // Zero-permission Photo Picker Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (previewBitmap != null) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 112.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("seller_quote_pick_photo_box")
                ) {
                    val bmp = previewBitmap
                    if (bmp != null) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Selected Scrap Board Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                            )
                            Text(
                                text = if (isUrdu) "✅ تصویر منتخب ہو گئی — تبدیل کرنے کے لیے ٹیپ کریں" else "✅ Photo attached • Tap to change",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldPrimary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Pick Board Photo",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isUrdu) "بورڈ / آئی سی کی تصویر منتخب کریں" else "Attach Board / IC Lot Photo",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isUrdu) {
                                        "بغیر کسی اسٹوریج پرمیشن کے گیلری سے محفوظ انتخاب (اختیاری)"
                                    } else {
                                        "Zero-permission Android Photo Picker (Optional)"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Category Presets
                Text(
                    text = if (isUrdu) "مال کی قسم منتخب کریں:" else "1. Select Scrap / IC Category:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SellerPhotoQuoteHelper.lotPresets.forEachIndexed { idx, preset ->
                        val isSelected = selectedPresetIdx == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) EmeraldPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedPresetIdx = idx }
                                .testTag("seller_quote_preset_$idx")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (isUrdu) preset.titleUr else preset.titleEn,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Quantity & Quick Chips
                OutlinedTextField(
                    value = quantityInput,
                    onValueChange = { raw ->
                        if (raw.length <= 7 && raw.all { it.isDigit() || it == '.' }) {
                            quantityInput = raw
                        }
                    },
                    label = {
                        Text(
                            text = if (isUrdu) "تعداد / وزن (${estimate.unitLabel})" else "Quantity / Weight (${estimate.unitLabel})",
                            fontSize = 11.5.sp
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seller_quote_qty_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("5", "10", "25", "50").forEach { q ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (quantityInput == q) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { quantityInput = q }
                                .testTag("seller_quote_quick_qty_$q")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "$q ${estimate.unitLabel}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (quantityInput == q) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Condition Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SellerPhotoQuoteHelper.conditionOptions.forEachIndexed { idx, (label, _) ->
                        val active = selectedConditionIdx == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) GoldAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (active) GoldAccent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedConditionIdx = idx }
                                .testTag("seller_quote_condition_$idx")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Live Calculated Mandi Payout Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldPrimary.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seller_quote_estimate_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (isUrdu) {
                                "تخمینہ منڈی ویلیو (${selectedCity.cityName}):"
                            } else {
                                "Estimated ${selectedCity.cityName} Mandi Value:"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Rs. ${String.format(Locale.US, "%,d", estimate.lowEstimatePkr.roundToInt())} – Rs. ${String.format(Locale.US, "%,d", estimate.highEstimatePkr.roundToInt())} PKR",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontFeatureSettings = "tnum"
                            ),
                            color = EmeraldPrimary
                        )
                        Text(
                            text = "~Rs. ${estimate.unitRatePkr.roundToInt()} per ${estimate.unitLabel} • ${loyaltyStatus.tier.emoji} ${loyaltyStatus.tier.titleEn}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sellerName,
                        onValueChange = { sellerName = it },
                        label = { Text(if (isUrdu) "نام / دکان" else "Name / Shop", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("seller_quote_name_input")
                    )
                    OutlinedTextField(
                        value = sellerPhone,
                        onValueChange = { sellerPhone = it },
                        label = { Text(if (isUrdu) "فون نمبر" else "Phone", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("seller_quote_phone_input")
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isUrdu) "مزید تفصیل / بلٹی شہر (اختیاری)" else "Lot Note / Biltee Info (Optional)", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seller_quote_notes_input")
                )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                Button(
                    onClick = {
                        if (isSending) return@Button
                        isSending = true
                        if (sellerName.isNotBlank() || sellerPhone.isNotBlank()) {
                            viewModel.updateCustomerRegistration(context, sellerName, sellerPhone)
                        }
                        viewModel.recordSellerPhotoQuoteActivity(context, estimate.midEstimatePkr)
                        val caption = SellerPhotoQuoteHelper.formatInquiryMessage(
                            sellerName = sellerName,
                            sellerPhone = sellerPhone,
                            city = selectedCity,
                            preset = selectedPreset,
                            quantity = parsedQty,
                            conditionLabel = selectedCondition.first,
                            estimate = estimate,
                            loyaltyTier = loyaltyStatus.tier,
                            notes = notes
                        )
                        val photoUri = pickedPhotoUri
                        if (photoUri != null) {
                            coroutineScope.launch {
                                try {
                                    val cached = withContext(Dispatchers.IO) {
                                        SellerPhotoQuoteHelper.writeInquiryImageCacheFile(
                                            context.applicationContext,
                                            photoUri
                                        )
                                    }
                                    if (cached != null) {
                                        SellerPhotoQuoteHelper.launchPhotoQuoteShareChooser(
                                            context = context,
                                            imageFile = cached,
                                            captionText = caption
                                        )
                                    } else {
                                        viewModel.contactPreferredDealerWhatsApp(context, caption)
                                    }
                                } finally {
                                    isSending = false
                                }
                            }
                        } else {
                            isSending = false
                            viewModel.contactPreferredDealerWhatsApp(context, caption)
                            Toast.makeText(
                                context,
                                if (isUrdu) "واٹس ایپ کوٹ کھل رہا ہے..." else "Opening WhatsApp inquiry...",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    enabled = !isSending,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("seller_quote_share_whatsapp_button")
                ) {
                    Icon(
                        imageVector = if (pickedPhotoUri != null) Icons.Default.Send else Icons.Default.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (pickedPhotoUri != null) {
                            if (isUrdu) "تصویر + ریٹ کوٹ واٹس ایپ کریں" else "Send Board Photo + Quote"
                        } else {
                            if (isUrdu) "فوری ریٹ کوٹ واٹس ایپ کریں" else "Send Instant Quote on WhatsApp"
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (pickedPhotoUri != null) {
                    OutlinedButton(
                        onClick = {
                            if (sellerName.isNotBlank() || sellerPhone.isNotBlank()) {
                                viewModel.updateCustomerRegistration(context, sellerName, sellerPhone)
                            }
                            viewModel.recordSellerPhotoQuoteActivity(context, estimate.midEstimatePkr)
                            val caption = SellerPhotoQuoteHelper.formatInquiryMessage(
                                sellerName = sellerName,
                                sellerPhone = sellerPhone,
                                city = selectedCity,
                                preset = selectedPreset,
                                quantity = parsedQty,
                                conditionLabel = selectedCondition.first,
                                estimate = estimate,
                                loyaltyTier = loyaltyStatus.tier,
                                notes = notes
                            )
                            viewModel.contactPreferredDealerWhatsApp(context, caption)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("seller_quote_direct_wa_button")
                    ) {
                        Text(
                            text = if (isUrdu) "صرف ٹیکسٹ پیغام ڈیلر کو بھیجیں" else "Send Text Estimate Directly to Dealer",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    }
                    }
                }
            }
        }
    }
}
