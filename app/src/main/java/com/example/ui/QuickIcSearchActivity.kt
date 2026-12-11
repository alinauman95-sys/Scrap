package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
import com.example.data.repository.OnlineIcLookupRepository
import com.example.data.repository.OnlineIcLookupResult
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MyApplicationTheme
import com.example.util.QuickAccessContract
import com.example.widget.QuickIcWidgetProvider
import com.google.firebase.FirebaseApp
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        runCatching { ScrapRepository.initLocal(applicationContext) }
        runCatching { FirebaseApp.initializeApp(applicationContext) }
        runCatching {
            IcDecoderEngine.initFromAssets(applicationContext)
            IcDecoderEngine.warmUpCache()
        }

        initialQueryState.value = extractInitialQuery(intent)

        val isDarkMode = PreferencesManager.isDarkMode(applicationContext)
        val isUrdu = PreferencesManager.getAppLanguage(applicationContext) == "ur"

        setContent {
            MyApplicationTheme(darkTheme = isDarkMode) {
                QuickIcPopupContent(
                    initialQuery = initialQueryState.value,
                    isUrdu = isUrdu,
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
        val next = extractInitialQuery(intent)
        if (next.isNotBlank()) {
            initialQueryState.value = next
        }
    }

    private fun extractInitialQuery(incoming: Intent?): String {
        val preset = QuickAccessContract.sanitizeIncomingIcQuery(
            incoming?.getStringExtra(QuickAccessContract.EXTRA_PRESET_IC)
        )
        if (preset.isNotBlank()) return preset

        if (incoming?.getBooleanExtra(QuickAccessContract.EXTRA_AUTO_PASTE, false) == true) {
            val clipText = readClipboardText()
            val cleaned = QuickAccessContract.sanitizeIncomingIcQuery(clipText)
            if (cleaned.isNotBlank()) return cleaned
        }

        return QuickAccessContract.sanitizeIncomingIcQuery(
            PreferencesManager.loadLastWidgetIcResult(applicationContext)?.code
        )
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
        startActivity(launchIntent)
        finish()
    }
}

@Composable
private fun QuickIcPopupContent(
    initialQuery: String,
    isUrdu: Boolean,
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

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching {
                IcDecoderEngine.initFromAssets(context.applicationContext)
                IcDecoderEngine.warmUpCache()
            }
        }
        engineWarmed = true
        runCatching { focusRequester.requestFocus() }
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
                            val clean = QuickAccessContract.sanitizeIncomingIcQuery(clipText)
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
