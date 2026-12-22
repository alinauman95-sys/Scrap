package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ScrapRateItem
import com.example.data.repository.BundleLineItem
import com.example.data.repository.MandiUpgradesStore
import com.example.data.repository.RateLockToken
import com.example.data.repository.SavedScrapBundle
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RateDownRed
import com.example.ui.viewmodel.ScrapViewModel
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

private fun fmtPkr(v: Double): String =
    String.format(Locale.US, "%,d", if (v.isFinite()) v.roundToLong() else 0L)

// ------------------------------------------------------------------
// Feature 4: Daily Rate-Lock Token (2-Hour Guarantee)
// ------------------------------------------------------------------
@Composable
fun RateLockTokenDialog(
    token: RateLockToken,
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onSendWhatsApp: (RateLockToken) -> Unit
) {
    val context = LocalContext.current
    var remainingSec by remember(token.code) { mutableLongStateOf(token.remainingSeconds()) }

    LaunchedEffect(token.code) {
        while (remainingSec > 0L) {
            delay(1000L)
            remainingSec = token.remainingSeconds()
        }
    }

    val hh = remainingSec / 3600L
    val mm = (remainingSec % 3600L) / 60L
    val ss = remainingSec % 60L
    val countdown = String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, GoldAccent.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rate_lock_token_dialog")
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = GoldAccent)
                        Text(
                            text = if (isUrdu) "2 گھنٹے ریٹ لاک ٹوکن" else "2-Hour Rate Lock Token",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldPrimary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = token.code,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = EmeraldPrimary,
                            modifier = Modifier.testTag("rate_lock_code_text")
                        )
                        Text(
                            text = token.itemName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Rs. ${fmtPkr(token.lockedPricePkr)} / ${token.unit} • ${token.cityName}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = GoldAccent
                        )
                        Text(
                            text = if (remainingSec > 0L) {
                                if (isUrdu) "میعاد باقی: $countdown" else "Valid for: $countdown"
                            } else {
                                if (isUrdu) "میعاد ختم ہو گئی" else "Token Expired"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (remainingSec > 0L) EmeraldPrimary else RateDownRed
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("Rate Lock Code", token.code))
                            Toast.makeText(context, "Copied ${token.code}", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isUrdu) "کاپی" else "Copy")
                    }
                    Button(
                        onClick = { onSendWhatsApp(token) },
                        enabled = remainingSec > 0L,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 48.dp)
                            .testTag("rate_lock_send_wa_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isUrdu) "واٹس ایپ پر لاک" else "Send WhatsApp", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------
// Feature 6: Saved Scrap Bundles (Quick Re-Quote)
// ------------------------------------------------------------------
@Composable
fun SavedBundlesDialog(
    viewModel: ScrapViewModel,
    onDismiss: () -> Unit,
    onAddBundleToCalc: (SavedScrapBundle) -> Unit
) {
    val context = LocalContext.current
    val isUrdu by viewModel.isUrdu.collectAsState()
    val bundles by viewModel.savedBundles.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val allRates by viewModel.allRates.collectAsState()
    val cityRates = remember(allRates, selectedCity) { ScrapRepository.getRatesForCity(selectedCity) }

    var showCreate by remember { mutableStateOf(false) }
    var bundleName by remember { mutableStateOf("") }
    var pickQty by remember { mutableStateOf("1") }
    var selectedRateId by remember(cityRates) { mutableStateOf(cityRates.firstOrNull()?.id.orEmpty()) }
    val draftLines = remember { mutableStateListOf<BundleLineItem>() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .testTag("saved_bundles_dialog")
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
                    Text(
                        text = if (isUrdu) "📦 محفوظ بنڈلز (فوری ریٹ)" else "📦 My Saved Scrap Bundles",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                if (!showCreate) {
                    Button(
                        onClick = { showCreate = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("create_new_bundle_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isUrdu) "نیا بنڈل بنائیں" else "Create Usual Scrap Bundle", fontWeight = FontWeight.Bold)
                    }

                    if (bundles.isEmpty()) {
                        Text(
                            text = if (isUrdu) "اپنا روزمرہ مال محفوظ کریں اور روزانہ ایک ٹیپ میں تازہ قیمت دیکھیں۔"
                            else "Save your usual lot (e.g. 5kg 4G boards + 10x 64GB ICs) to check today's live payout in one tap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        bundles.forEach { b ->
                            val liveTotal = MandiUpgradesStore.calculateBundleLiveTotal(b, cityRates)
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(b.name, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                            Text(
                                                text = b.items.joinToString(", ") { "${it.quantity.toInt()}× ${it.name.take(18)}" },
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { viewModel.deleteSavedBundle(context, b.id) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Bundle", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                    Text(
                                        text = if (isUrdu) "آج کی لائیو قیمت: Rs. ${fmtPkr(liveTotal)}" else "Today's Live Payout: Rs. ${fmtPkr(liveTotal)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = EmeraldPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = { onAddBundleToCalc(b) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isUrdu) "بل میں ڈالیں" else "Load to Calc", fontSize = 11.5.sp)
                                        }
                                        Button(
                                            onClick = {
                                                val msg = "Assalam-o-Alaikum, please quote my saved bundle *${b.name}* (${selectedCity.cityName}):\n" +
                                                    b.items.joinToString("\n") { "• ${it.quantity} ${it.unit} — ${it.name}" } +
                                                    "\nEstimated Total: Rs. ${fmtPkr(liveTotal)}"
                                                viewModel.contactAliMalikWhatsApp(context, msg)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isUrdu) "کوٹ بھیجیں" else "WhatsApp", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = bundleName,
                        onValueChange = { bundleName = it },
                        label = { Text(if (isUrdu) "بنڈل کا نام" else "Bundle Name (e.g. Weekly 5G Lot)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (isUrdu) "آئٹم منتخب کریں:" else "Pick Rate Item:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        cityRates.take(16).forEach { r ->
                            FilterChip(
                                selected = selectedRateId == r.id,
                                onClick = { selectedRateId = r.id },
                                label = { Text(r.name.take(18), fontSize = 11.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = pickQty,
                            onValueChange = { pickQty = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Qty") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                val r = cityRates.firstOrNull { it.id == selectedRateId } ?: return@OutlinedButton
                                val q = pickQty.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 } ?: 1.0
                                draftLines.add(BundleLineItem(r.id, r.name, r.unit, q))
                                pickQty = "1"
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (isUrdu) "+ شامل کریں" else "+ Add Line")
                        }
                    }
                    draftLines.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("• ${line.quantity} ${line.unit} — ${line.name}", fontSize = 11.5.sp, modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = { if (idx in draftLines.indices) draftLines.removeAt(idx) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = {
                                showCreate = false
                                draftLines.clear()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (bundleName.isBlank() || draftLines.isEmpty()) {
                                    Toast.makeText(context, "Enter name & add at least 1 item", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                viewModel.saveNewScrapBundle(context, bundleName.trim(), draftLines.toList())
                                bundleName = ""
                                draftLines.clear()
                                showCreate = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text("Save Bundle", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------
// Feature 3: Photo Proof & Lot Condition Archive
// ------------------------------------------------------------------
@Composable
fun LotPhotoProofDialog(
    invoiceId: String,
    isUrdu: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var proofs by remember(invoiceId) {
        mutableStateOf(MandiUpgradesStore.loadAllLotProofs(context).filter { it.invoiceId == invoiceId })
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val saved = MandiUpgradesStore.saveLotProofFromUri(context, invoiceId, uri, caption)
        if (saved != null) {
            caption = ""
            proofs = MandiUpgradesStore.loadAllLotProofs(context).filter { it.invoiceId == invoiceId }
            Toast.makeText(context, "Lot photo attached!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Max ${MandiUpgradesStore.MAX_LOT_PHOTOS_PER_BILL} photos or file > 6MB", Toast.LENGTH_SHORT).show()
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("lot_photo_proof_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isUrdu) "📸 لاٹ فوٹو ثبوت ($invoiceId)" else "📸 Lot Photo Proof",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }
                Text(
                    text = if (isUrdu) "وزن، بورڈ کنڈیشن یا ٹوٹی چپ کی زیادہ سے زیادہ 3 تصاویر محفوظ کریں۔"
                    else "Attach up to 3 photos (board front/back, cracked chip, or weight scale reading) for bill $invoiceId.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text(if (isUrdu) "تصویر کی تفصیل (اختیاری)" else "Caption (e.g. Scale 2.4kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    enabled = proofs.size < MandiUpgradesStore.MAX_LOT_PHOTOS_PER_BILL,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isUrdu) "تصویر شامل کریں (${proofs.size}/3)" else "Attach Photo (${proofs.size}/3)", fontWeight = FontWeight.Bold)
                }

                proofs.forEach { p ->
                    val bmp = remember(p.localPath) {
                        runCatching {
                            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                            BitmapFactory.decodeFile(p.localPath, opts)
                        }.getOrNull()
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = p.caption.ifBlank { "Lot proof photo" },
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.DarkGray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("IMG", fontSize = 10.sp, color = Color.White)
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.caption.ifBlank { "Proof Photo" }, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(
                                    text = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(p.timestamp)),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    MandiUpgradesStore.deleteLotProof(context, p.id)
                                    proofs = MandiUpgradesStore.loadAllLotProofs(context).filter { it.invoiceId == invoiceId }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Photo", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------
// Feature 5: 1-Tap Overdue Udhaar Reminders
// ------------------------------------------------------------------
@Composable
fun OverdueUdhaarReminderDialog(
    viewModel: ScrapViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isUrdu by viewModel.isUrdu.collectAsState()
    val customers by viewModel.customers.collectAsState()
    val invoices by viewModel.posInvoices.collectAsState()
    var minDays by remember { mutableStateOf(0) }

    val overdueList = remember(customers, invoices, minDays) {
        MandiUpgradesStore.computeOverdueUdhaar(customers, invoices, minDays)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .testTag("overdue_udhaar_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = GoldAccent)
                        Text(
                            text = if (isUrdu) "ادھار وصولی یاد دہانی" else "Overdue Udhaar Reminders",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0 to "All Udhaar", 3 to "3+ Days", 7 to "7+ Days", 15 to "15+ Days").forEach { (days, label) ->
                        FilterChip(
                            selected = minDays == days,
                            onClick = { minDays = days },
                            label = { Text(label, fontSize = 11.sp) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }

                if (overdueList.isEmpty()) {
                    Text(
                        text = if (isUrdu) "اس مدت میں کوئی ادھار بقایا نہیں ہے۔" else "No overdue Udhaar parties in this filter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(overdueList, key = { it.customer.id }) { entry ->
                            val badgeColor = when {
                                entry.daysOverdue >= 15 -> RateDownRed
                                entry.daysOverdue >= 7 -> GoldAccent
                                else -> EmeraldPrimary
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.customer.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(
                                            text = "Rs. ${fmtPkr(entry.customer.balanceDuePkr)} • ${entry.daysOverdue}d overdue",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = badgeColor
                                        )
                                    }
                                    Button(
                                        onClick = { viewModel.sendOverdueUdhaarReminderWhatsApp(context, entry) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("send_udhaar_reminder_${entry.customer.id}")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isUrdu) "یاد دلائیں" else "Remind", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
