package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.IntentCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcScanResult
import com.example.data.repository.IcScannerEngine
import com.example.data.repository.OnlineIcLookupRepository
import com.example.data.repository.OnlineIcLookupResult
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.util.QuickAccessContract
import com.example.util.VoiceAnnouncer
import com.example.util.WhatsAppOverlayHelper
import com.example.widget.QuickIcWidgetProvider
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Lightweight translucent floating popup activity launched from the Home Screen Widget,
 * Quick Settings Tile, Persistent Quick Bubble Notification, or App Shortcuts.
 * Lets users search any IC number and see live PKR rates without opening the full app.
 */
class QuickIcSearchActivity : ComponentActivity() {

    private var initialQueryState = mutableStateOf("")
    private var sharedImageUrisState = mutableStateOf<List<Uri>>(emptyList())
    private var hideIcSearchRatesState = mutableStateOf(false)

    private fun resolveHideIcRates(): Boolean {
        val localHide = PreferencesManager.isHideIcSearchRates(applicationContext)
        val isAdminActive = runCatching {
            ScrapRepository.isAuthorizedAdminEmail(Firebase.auth.currentUser?.email)
        }.getOrDefault(false)
        return if (isAdminActive) {
            localHide
        } else {
            localHide || PreferencesManager.isHideIcSearchRatesForCustomers(applicationContext)
        }
    }

    override fun onResume() {
        super.onResume()
        hideIcSearchRatesState.value = resolveHideIcRates()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        runCatching { ScrapRepository.initLocal(applicationContext) }
        runCatching { FirebaseApp.initializeApp(applicationContext) }
        runCatching {
            IcDecoderEngine.initFromAssets(applicationContext)
            IcDecoderEngine.warmUpCache()
        }

        sharedImageUrisState.value = extractSharedImageUris(intent)
        initialQueryState.value = extractInitialQuery(intent)
        hideIcSearchRatesState.value = resolveHideIcRates()

        val isDarkMode = PreferencesManager.isDarkMode(applicationContext)
        val isUrdu = PreferencesManager.getAppLanguage(applicationContext) == "ur"

        setContent {
            MyApplicationTheme(darkTheme = isDarkMode) {
                QuickIcPopupContent(
                    initialQuery = initialQueryState.value,
                    sharedImageUris = sharedImageUrisState.value,
                    isUrdu = isUrdu,
                    hideRates = hideIcSearchRatesState.value,
                    onOpenFullApp = { code, openScanner ->
                        openMainApp(code = code, openScanner = openScanner)
                    },
                    onDismiss = { finish() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val shared = extractSharedImageUris(intent)
        if (shared.isNotEmpty()) {
            sharedImageUrisState.value = shared
        }
        val next = extractInitialQuery(intent)
        if (next.isNotBlank()) {
            initialQueryState.value = next
        }
    }

    private fun extractSharedImageUris(incoming: Intent?): List<Uri> {
        if (incoming == null) return emptyList()
        if (incoming.type?.startsWith("image/") != true) return emptyList()
        return when (incoming.action) {
            Intent.ACTION_SEND -> {
                listOfNotNull(IntentCompat.getParcelableExtra(incoming, Intent.EXTRA_STREAM, Uri::class.java))
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                IntentCompat.getParcelableArrayListExtra(incoming, Intent.EXTRA_STREAM, Uri::class.java)
                    .orEmpty()
                    .filterNotNull()
                    .take(MAX_BATCH_PHOTOS)
            }
            else -> emptyList()
        }
    }

    private fun extractInitialQuery(incoming: Intent?): String {
        val preset = QuickAccessContract.extractBestIcCodeFromText(
            incoming?.getStringExtra(QuickAccessContract.EXTRA_PRESET_IC)
        )
        if (preset.isNotBlank()) return preset

        // Android text-selection menu ("Check IC") from any chat, browser, SMS, or PDF
        if (incoming?.action == Intent.ACTION_PROCESS_TEXT) {
            val selectedText = incoming.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
            val extracted = QuickAccessContract.extractBestIcCodeFromText(selectedText)
            if (extracted.isNotBlank()) return extracted
        }

        if (incoming?.action == Intent.ACTION_SEND) {
            val sharedText = incoming.getStringExtra(Intent.EXTRA_TEXT)
            val cleanedShared = QuickAccessContract.extractBestIcCodeFromText(sharedText)
            if (cleanedShared.isNotBlank()) return cleanedShared
            if (incoming.type?.startsWith("image/") == true) return ""
        }

        if (incoming?.action == Intent.ACTION_SEND_MULTIPLE && incoming.type?.startsWith("image/") == true) {
            return ""
        }

        if (incoming?.getBooleanExtra(QuickAccessContract.EXTRA_AUTO_PASTE, false) == true) {
            val clipText = readClipboardText()
            val cleaned = QuickAccessContract.extractBestIcCodeFromText(clipText)
            if (cleaned.isNotBlank()) return cleaned
        }

        return QuickAccessContract.sanitizeIncomingIcQuery(
            PreferencesManager.loadLastWidgetIcResult(applicationContext)?.code
        )
    }

    companion object {
        private const val MAX_BATCH_PHOTOS = 10
    }

    private fun readClipboardText(): String {
        return runCatching {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty()
        }.getOrDefault("")
    }

    private fun openMainApp(code: String, openScanner: Boolean) {
        val cleanCode = QuickAccessContract.sanitizeIncomingIcQuery(code)
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(
                QuickAccessContract.EXTRA_OPEN_TAB,
                if (cleanCode.isNotBlank() || openScanner) "IC_CHECKER" else "RATES"
            )
            if (cleanCode.isNotBlank()) {
                putExtra(QuickAccessContract.EXTRA_IC_QUERY, cleanCode)
            }
            if (openScanner) {
                putExtra(QuickAccessContract.EXTRA_OPEN_SCANNER, true)
            }
        }
        runCatching { startActivity(launchIntent) }
        finish()
    }
}

private data class BatchPhotoScanItem(
    val index: Int,
    val display: WhatsAppOverlayHelper.WhatsAppOverlayDisplayModel,
    val primaryPricePkr: Double
)

@Composable
private fun QuickIcPopupContent(
    initialQuery: String,
    sharedImageUris: List<Uri> = emptyList(),
    isUrdu: Boolean,
    hideRates: Boolean = false,
    onOpenFullApp: (code: String, openScanner: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var onlineChip by remember { mutableStateOf<DecodedIcChip?>(null) }
    var isSearchingOnline by remember { mutableStateOf(false) }
    var onlineError by remember { mutableStateOf<String?>(null) }
    var engineWarmed by remember { mutableStateOf(false) }
    var isScanningSharedPhoto by remember { mutableStateOf(false) }
    var scanProgressText by remember { mutableStateOf("") }
    var photoScanDisplay by remember { mutableStateOf<WhatsAppOverlayHelper.WhatsAppOverlayDisplayModel?>(null) }
    var batchScanItems by remember { mutableStateOf<List<BatchPhotoScanItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching {
                IcDecoderEngine.initFromAssets(context.applicationContext)
                IcDecoderEngine.warmUpCache()
            }
        }
        engineWarmed = true
        if (sharedImageUris.isEmpty()) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    LaunchedEffect(sharedImageUris, engineWarmed) {
        if (sharedImageUris.isEmpty()) return@LaunchedEffect
        isScanningSharedPhoto = true
        photoScanDisplay = null
        batchScanItems = emptyList()

        val isAdminActive = runCatching {
            ScrapRepository.isAuthorizedAdminEmail(Firebase.auth.currentUser?.email)
        }.getOrDefault(false)
        val stealthOn = isAdminActive && PreferencesManager.isStealthModeEnabled(context.applicationContext)
        val stealthPct = PreferencesManager.getStealthMarginPercent(context.applicationContext)

        val scanned = mutableListOf<BatchPhotoScanItem>()
        sharedImageUris.forEachIndexed { idx, uri ->
            scanProgressText = if (sharedImageUris.size > 1) {
                if (isUrdu) "تصویر ${idx + 1} از ${sharedImageUris.size} اسکین ہو رہی ہے..."
                else "Scanning photo ${idx + 1} of ${sharedImageUris.size}..."
            } else {
                if (isUrdu) "شیئر کی گئی تصویر سے GB و آئی سی پڑھا جا رہا ہے..."
                else "Scanning shared board photo offline..."
            }
            val scanResult = withContext(Dispatchers.IO) {
                val bmp = WhatsAppOverlayHelper.decodeUriBitmapSafely(context.applicationContext, uri)
                if (bmp == null) {
                    IcScanResult.Error("Could not read shared photo")
                } else {
                    try {
                        IcScannerEngine.scanFullScreenWhatsAppBitmap(bmp)
                    } finally {
                        if (!bmp.isRecycled) bmp.recycle()
                    }
                }
            }
            val model = WhatsAppOverlayHelper.buildOverlayDisplayModel(
                result = scanResult,
                isUrdu = isUrdu,
                stealthActive = stealthOn,
                stealthMarginPct = stealthPct
            )
            val estPrice = if (model.detectedPartNumber.isNotBlank()) {
                runCatching {
                    IcDecoderEngine.applyLiveRates(IcDecoderEngine.decode(model.detectedPartNumber)).scrapValuePkr
                }.getOrDefault(0.0)
            } else 0.0
            scanned.add(BatchPhotoScanItem(index = idx + 1, display = model, primaryPricePkr = estPrice))
        }

        if (sharedImageUris.size == 1) {
            val single = scanned.firstOrNull()?.display
            photoScanDisplay = single
            if (single != null && single.detectedPartNumber.isNotBlank()) {
                query = QuickAccessContract.sanitizeIncomingIcQuery(single.detectedPartNumber)
            }
        } else {
            batchScanItems = scanned
            val firstMatched = scanned.firstOrNull { it.display.detectedPartNumber.isNotBlank() }?.display
            if (firstMatched != null) {
                query = QuickAccessContract.sanitizeIncomingIcQuery(firstMatched.detectedPartNumber)
            }
        }
        isScanningSharedPhoto = false
    }

    val decodedChip = remember(query, onlineChip, engineWarmed) {
        val clean = QuickAccessContract.sanitizeIncomingIcQuery(query)
        if (clean.isBlank()) {
            null
        } else {
            val matchedOnline = onlineChip?.takeIf {
                it.partNumber.equals(clean, ignoreCase = true)
            }
            val base = matchedOnline ?: IcDecoderEngine.decode(clean)
            IcDecoderEngine.applyLiveRates(base)
        }
    }

    // Persist last looked-up IC to Home Screen Widget whenever decoded changes cleanly
    LaunchedEffect(decodedChip?.partNumber, decodedChip?.scrapValuePkr) {
        val chip = decodedChip ?: return@LaunchedEffect
        if (chip.partNumber.isNotBlank() && !IcDecoderEngine.isUnverifiedChip(chip)) {
            PreferencesManager.saveLastWidgetIcResult(
                context = context.applicationContext,
                code = chip.partNumber,
                summary = QuickAccessContract.formatWidgetIcSummary(chip),
                pricePkr = chip.scrapValuePkr
            )
            PreferencesManager.setLastSearchedIc(context.applicationContext, chip.partNumber)
            QuickIcWidgetProvider.refreshAllWidgets(context.applicationContext)
        }
    }

    val quickPresets = remember {
        listOf("KMQE10013M", "KM8V8001JM", "KMRH60014A", "KLUDG4U1EA", "H9QT0GECN6")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 14.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("quick_ic_popup_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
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
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = "IC Search",
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isUrdu) "فوری آئی سی سرچ" else "Quick IC Search",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isUrdu) "بغیر ایپ کھولے براہِ راست ریٹ دیکھیں" else "Search IC & rate without opening full app",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onOpenFullApp(query, false) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quick_popup_open_app_icon")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Open Full App",
                                tint = EmeraldPrimary
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("quick_popup_close_icon")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Search Box + Paste
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { next ->
                            query = QuickAccessContract.sanitizeIncomingIcQuery(next)
                            onlineError = null
                        },
                        label = {
                            Text(
                                text = if (isUrdu) "آئی سی نمبر لکھیں" else "Enter IC Code",
                                fontSize = 12.sp
                            )
                        },
                        placeholder = { Text("e.g. KMQE10013M", fontSize = 12.sp) },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = EmeraldPrimary
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = {
                                    query = ""
                                    onlineChip = null
                                    onlineError = null
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear"
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { keyboardController?.hide() }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester)
                            .testTag("quick_popup_ic_input")
                    )

                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val clipText = cm?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                            val clean = QuickAccessContract.extractBestIcCodeFromText(clipText)
                            if (clean.isNotBlank()) {
                                query = clean
                                onlineError = null
                            } else {
                                Toast.makeText(
                                    context,
                                    if (isUrdu) "کلپ بورڈ پر کوئی آئی سی نمبر نہیں ملا" else "No IC code found in clipboard",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("quick_popup_paste_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentPaste,
                            contentDescription = "Paste IC",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Quick Preset Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickPresets.forEach { preset ->
                        FilterChip(
                            selected = query.equals(preset, ignoreCase = true),
                            onClick = {
                                query = preset
                                onlineError = null
                                keyboardController?.hide()
                            },
                            label = {
                                Text(
                                    text = preset,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        )
                    }
                }

                // Shared WhatsApp Board Photo OCR Banner (Single & Multi-Photo Batch)
                if (isScanningSharedPhoto) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldPrimary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().testTag("quick_popup_photo_scanning")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = EmeraldPrimary)
                            Text(
                                text = scanProgressText.ifBlank {
                                    if (isUrdu) "تصویر اسکین ہو رہی ہے..." else "Scanning shared board photo offline..."
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else if (batchScanItems.isNotEmpty()) {
                    val matchedCount = batchScanItems.count { it.display.found }
                    val totalEstPkr = batchScanItems.sumOf { it.primaryPricePkr }
                    val summaryCopy = batchScanItems.joinToString("\n") { item ->
                        val tag = "Photo #${item.index}: "
                        if (item.display.found) {
                            if (hideRates) {
                                "$tag${item.display.capacityHeadline} | ${item.display.chipCodeLine}"
                            } else {
                                "$tag${item.display.capacityHeadline} | ${item.display.chipCodeLine} | ${item.display.priceLine}"
                            }
                        } else {
                            "${tag}No IC found"
                        }
                    }
                    val summarySpeech = buildString {
                        append(
                            if (isUrdu) "${batchScanItems.size} میں سے $matchedCount تصاویر میں آئی سی ملا۔ "
                            else "Matched $matchedCount of ${batchScanItems.size} photos. "
                        )
                        batchScanItems.filter { it.display.found }.take(5).forEach { item ->
                            append("${item.display.capacityHeadline}. ")
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldPrimary.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("quick_popup_batch_results")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isUrdu) {
                                        "📸 ${batchScanItems.size} تصاویر • $matchedCount میچ"
                                    } else {
                                        "📸 ${batchScanItems.size} Photos • $matchedCount Matched"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = EmeraldPrimary
                                )
                                if (!hideRates && totalEstPkr > 0.0) {
                                    Text(
                                        text = QuickAccessContract.formatPkrRateShort(totalEstPkr),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                            }

                            batchScanItems.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (item.display.found) EmeraldPrimary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = item.display.detectedPartNumber.isNotBlank()) {
                                            query = QuickAccessContract.sanitizeIncomingIcQuery(item.display.detectedPartNumber)
                                            onlineError = null
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "#${item.index} • ${item.display.capacityHeadline}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (item.display.found) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (item.display.chipCodeLine.isNotBlank()) {
                                            Text(
                                                text = item.display.chipCodeLine,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontSize = 10.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (!hideRates && item.display.priceLine.isNotBlank()) {
                                            Text(
                                                text = item.display.priceLine,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = GoldAccent
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { VoiceAnnouncer.speak(context, summarySpeech, preferUrdu = isUrdu) },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text(if (isUrdu) "🔊 سب سنیں" else "🔊 Speak All", fontSize = 11.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("Malik IC Batch Scan", summaryCopy))
                                        Toast.makeText(
                                            context,
                                            if (isUrdu) "تمام رزلٹس کاپی ہو گئے" else "All photo results copied",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("quick_popup_batch_copy_btn")
                                ) {
                                    Text(if (isUrdu) "📋 سب کاپی" else "📋 Copy All", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                } else {
                    photoScanDisplay?.let { photoRes ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (photoRes.found) EmeraldPrimary.copy(alpha = 0.12f) else GoldAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, if (photoRes.found) EmeraldPrimary else GoldAccent),
                            modifier = Modifier.fillMaxWidth().testTag("quick_popup_photo_result")
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "📸 ${photoRes.capacityHeadline}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (photoRes.found) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                if (photoRes.chipsBreakdown.isNotBlank()) {
                                    Text(
                                        text = photoRes.chipsBreakdown,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (!hideRates && !photoRes.stealthOfferLine.isNullOrBlank()) {
                                    Text(
                                        text = photoRes.stealthOfferLine,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = GoldAccent
                                    )
                                }
                                if (photoRes.speechText.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = { VoiceAnnouncer.speak(context, photoRes.speechText, preferUrdu = isUrdu) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(
                                            text = if (hideRates) {
                                                if (isUrdu) "🔊 آواز میں سنیں" else "🔊 Speak Result"
                                            } else {
                                                if (isUrdu) "🔊 آواز میں سنیں" else "🔊 Speak GB & Rate"
                                            },
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Decoded IC Card
                if (decodedChip != null) {
                    val isUnverified = IcDecoderEngine.isUnverifiedChip(decodedChip)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isUnverified) GoldAccent.copy(alpha = 0.45f) else EmeraldPrimary.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_popup_result_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = decodedChip.partNumber,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${decodedChip.manufacturer} • ${decodedChip.chipType}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (!hideRates) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = EmeraldPrimary.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = QuickAccessContract.formatPkrRateShort(decodedChip.scrapValuePkr),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = EmeraldPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                QuickSpecPill(label = "ROM", value = decodedChip.romCapacity, modifier = Modifier.weight(1f))
                                QuickSpecPill(label = "RAM", value = decodedChip.ramCapacity, modifier = Modifier.weight(1f))
                                QuickSpecPill(label = "BGA", value = decodedChip.bgaPackage, modifier = Modifier.weight(1f))
                            }

                            if (decodedChip.typicalPhones.isNotBlank()) {
                                Text(
                                    text = "Phones: ${decodedChip.typicalPhones}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isUnverified && query.length >= 4) {
                                OutlinedButton(
                                    onClick = {
                                        if (isSearchingOnline) return@OutlinedButton
                                        isSearchingOnline = true
                                        onlineError = null
                                        scope.launch(Dispatchers.IO) {
                                            when (val res = OnlineIcLookupRepository.lookupAndPersist(context.applicationContext, query)) {
                                                is OnlineIcLookupResult.Found -> {
                                                    withContext(Dispatchers.Main) {
                                                        onlineChip = res.chip
                                                        isSearchingOnline = false
                                                    }
                                                }
                                                is OnlineIcLookupResult.NotFound -> {
                                                    withContext(Dispatchers.Main) {
                                                        onlineError = if (isUrdu) "آن لائن ریکارڈ نہیں ملا" else "IC datasheet not found online"
                                                        isSearchingOnline = false
                                                    }
                                                }
                                                is OnlineIcLookupResult.Error -> {
                                                    withContext(Dispatchers.Main) {
                                                        onlineError = res.message
                                                        isSearchingOnline = false
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("quick_popup_online_lookup_btn")
                                ) {
                                    if (isSearchingOnline) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(if (isUrdu) "آن لائن تلاش جاری ہے..." else "Searching Cloud + AI...", fontSize = 12.sp)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Cloud,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isUrdu) "کلاؤڈ / AI سے درست تفصیل چیک کریں" else "Verify Exact Spec Online + AI",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            if (!onlineError.isNullOrBlank()) {
                                Text(
                                    text = onlineError ?: "",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isUrdu) {
                                "کوئی بھی eMCP / UFS / RAM نمبر اوپر لکھیں یا Paste کریں — ایپ کھولے بغیر فوری ریٹ نظر آئے گا۔"
                            } else {
                                "Type or Paste any eMCP, UFS, eMMC, or RAM part code above to get instant specs & live PKR scrap rates."
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Bottom Action Buttons (all >= 48dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (decodedChip != null) {
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(
                                    ClipData.newPlainText("Malik IC Rate", QuickAccessContract.buildQuickCopySummary(decodedChip))
                                )
                                Toast.makeText(
                                    context,
                                    if (isUrdu) "ریٹ اور تفصیل کاپی ہو گئی" else "IC spec & rate copied",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("quick_popup_copy_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Rate",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isUrdu) "کاپی" else "Copy", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = { onOpenFullApp(query, true) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("quick_popup_scan_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Camera Scan",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isUrdu) "کیمرہ" else "Scan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onOpenFullApp(query, false) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 48.dp)
                            .testTag("quick_popup_open_full_btn")
                    ) {
                        Text(
                            text = if (isUrdu) "مکمل ایپ" else "Full App",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickSpecPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value.ifBlank { "N/A" },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
