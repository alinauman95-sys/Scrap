package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.KeyEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.model.DecodedIcChip
import com.example.data.repository.PreferencesManager
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.util.EarbudStealthSettings
import com.example.util.SpokenGbMatchKind
import com.example.util.SpokenGbResult
import com.example.util.SpokenIcCodeMatcher
import com.example.util.VoiceAnnouncer
import kotlinx.coroutines.delay

/**
 * 100% Free, Zero-API, Zero-Billing Hands-Free Earbud Voice GB Lookup Dialog.
 * Uses native Android SpeechRecognizer + TextToSpeech routed to connected Bluetooth/wired earbuds
 * and resolves even short spoken prefixes (e.g. "KMQE", "KM8V", "kay em eight v") offline.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EarbudVoiceGbDialog(
    icCatalog: List<DecodedIcChip>,
    isUrdu: Boolean,
    onDismiss: () -> Unit,
    onSelectDecodedCode: (String) -> Unit,
    onAddToBill: (DecodedIcChip) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val stealthSettings = remember { EarbudStealthSettings.load(context) }
    val rootFocusRequester = remember { FocusRequester() }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var discreetOnlyGb by remember { mutableStateOf(true) }
    var earbudsOnlySafety by remember { mutableStateOf(stealthSettings.earbudsOnlySafety) }
    var autoLoopListening by remember { mutableStateOf(stealthSettings.autoLoopEnabled) }
    var isPocketBlackActive by remember { mutableStateOf(false) }

    var isListening by remember { mutableStateOf(false) }
    var statusText by remember {
        mutableStateOf(
            if (stealthSettings.wakeWordEnabled) {
                if (isUrdu) "مائیک دبائیں اور \"${stealthSettings.wakeWord}\" بول کر کوڈ بتائیں"
                else "Tap Mic & say \"${stealthSettings.wakeWord}\" + IC code"
            } else {
                if (isUrdu) "مائیک دبائیں اور شروع کے 3–5 حروف بولیں"
                else "Tap Mic & speak first 3–5 letters of the IC code"
            }
        )
    }
    var lastTranscript by remember { mutableStateOf("") }
    var manualInput by remember { mutableStateOf("") }
    var currentResult by remember { mutableStateOf<SpokenGbResult?>(null) }
    var earbudStatus by remember { mutableStateOf(SpokenIcCodeMatcher.getEarbudConnectionStatus(context)) }
    var pendingRestartTick by remember { mutableStateOf(0) }
    var recognizerInstance by remember { mutableStateOf<SpeechRecognizer?>(null) }
    var userStoppedManually by remember { mutableStateOf(false) }

    fun refreshEarbuds() {
        earbudStatus = SpokenIcCodeMatcher.getEarbudConnectionStatus(context)
    }

    fun speakResultAndMaybeLoop(res: SpokenGbResult, allowRestart: Boolean) {
        if (res.matchKind == SpokenGbMatchKind.IGNORED_CHATTER) {
            if (allowRestart && autoLoopListening && !userStoppedManually) {
                pendingRestartTick++
            }
            return
        }
        refreshEarbuds()
        val spokenText = when {
            discreetOnlyGb && isUrdu -> res.whisperTextUr
            discreetOnlyGb -> res.whisperTextEn
            isUrdu -> res.fullTextUr
            else -> res.fullTextEn
        }
        if (spokenText.isBlank()) {
            if (allowRestart && autoLoopListening && !userStoppedManually) {
                pendingRestartTick++
            }
            return
        }
        val shouldSkipForSpeaker = earbudsOnlySafety && !earbudStatus.isConnected
        if (shouldSkipForSpeaker) {
            statusText = if (isUrdu) "ایئربڈز منسلک نہیں — اسپیکر خاموش رکھا گیا"
            else "Earbuds not connected — kept silent on speaker"
            if (allowRestart && autoLoopListening && !userStoppedManually) {
                pendingRestartTick++
            }
            return
        }
        VoiceAnnouncer.speakToEarbuds(
            context = context,
            text = spokenText,
            preferUrdu = isUrdu,
            earbudsOnly = earbudsOnlySafety,
            speechRate = if (discreetOnlyGb) 1.08f else 0.96f,
            onDone = {
                if (allowRestart && autoLoopListening && !userStoppedManually) {
                    pendingRestartTick++
                }
            }
        )
    }

    fun resolveAndAnnounce(
        spokenRaw: String,
        allowRestart: Boolean,
        isSampleTap: Boolean = false
    ) {
        lastTranscript = spokenRaw
        val effectiveSettings = stealthSettings.copy(
            wakeWordEnabled = if (isSampleTap) false else stealthSettings.wakeWordEnabled,
            earbudsOnlySafety = earbudsOnlySafety,
            autoLoopEnabled = autoLoopListening
        )
        val res = SpokenIcCodeMatcher.resolveSpokenGb(spokenRaw, icCatalog, effectiveSettings)
        if (res.matchKind == SpokenGbMatchKind.IGNORED_CHATTER) {
            // Keep completely silent — do not overwrite a valid last match card or speak!
            statusText = if (isUrdu) "عام گفتگو نظر انداز کی گئی — سن رہا ہوں"
            else "Ignored chatter — staying silent (${res.fullTextEn})"
            if (allowRestart && autoLoopListening && !userStoppedManually) {
                pendingRestartTick++
            }
            return
        }
        currentResult = res
        statusText = if (res.normalizedCode.isNotBlank()) {
            "${res.normalizedCode} → ${res.headlineGb}"
        } else {
            res.whisperTextEn
        }
        speakResultAndMaybeLoop(res, allowRestart = allowRestart)
    }

    // Fallback system speech picker if device lacks inline RecognitionService
    val fallbackSpeechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val best = matches?.firstOrNull().orEmpty()
            if (best.isNotBlank()) {
                resolveAndAnnounce(best, allowRestart = false)
            }
        }
    }

    fun stopListening() {
        userStoppedManually = true
        isListening = false
        runCatching { recognizerInstance?.stopListening() }
        runCatching { recognizerInstance?.cancel() }
        VoiceAnnouncer.stop()
    }

    fun startListening() {
        refreshEarbuds()
        userStoppedManually = false
        if (!hasAudioPermission) return

        val canUseInline = runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)
        if (!canUseInline) {
            runCatching {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak IC code (e.g. K M Q E 6)")
                }
                fallbackSpeechLauncher.launch(intent)
            }.onFailure {
                statusText = if (isUrdu) "اس فون میں اسپیچ ریکگنیشن دستیاب نہیں — نیچے کوڈ لکھیں"
                else "Speech service unavailable — use quick code input below"
            }
            return
        }

        val sr = recognizerInstance ?: runCatching {
            SpeechRecognizer.createSpeechRecognizer(context)
        }.getOrNull()?.also { created ->
            created.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    statusText = if (isUrdu) "سن رہا ہوں… آئی سی کوڈ بولیں" else "Listening… speak IC code"
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                }
                override fun onError(error: Int) {
                    isListening = false
                    statusText = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                            if (stealthSettings.silentOnFailEnabled) {
                                if (isUrdu) "خاموش — اگلے کوڈ کا انتظار" else "Quiet — listening for next code"
                            } else {
                                if (isUrdu) "آواز صاف نہیں آئی — دوبارہ کوشش کریں" else "Didn't catch code — tap Mic or speak again"
                            }
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            if (isUrdu) "مائیک کی اجازت درکار ہے" else "Microphone permission required"
                        else ->
                            if (isUrdu) "دوبارہ کوشش کریں" else "Ready — tap Mic to speak again"
                    }
                    if (!userStoppedManually && autoLoopListening &&
                        (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
                    ) {
                        pendingRestartTick++
                    }
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (spoken.isNotBlank()) {
                        resolveAndAnnounce(spoken, allowRestart = true)
                    } else if (autoLoopListening && !userStoppedManually) {
                        pendingRestartTick++
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        lastTranscript = partial
                    }
                }
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            recognizerInstance = created
        }

        if (sr == null) {
            statusText = if (isUrdu) "مائیک شروع نہیں ہو سکا" else "Could not start microphone"
            return
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 900L)
        }
        runCatching {
            sr.cancel()
            sr.startListening(intent)
            isListening = true
        }.onFailure {
            isListening = false
            statusText = if (isUrdu) "دوبارہ مائیک دبائیں" else "Tap Mic again to listen"
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            startListening()
        } else {
            statusText = if (isUrdu) "آواز کے لیے مائیک کی اجازت دیں یا نیچے کوڈ ٹائپ کریں"
            else "Grant mic permission for voice, or type/tap a code below"
        }
    }

    // Hands-free auto-loop restarts mic shortly after earbuds finish speaking
    LaunchedEffect(pendingRestartTick) {
        if (pendingRestartTick > 0 && autoLoopListening && !userStoppedManually && hasAudioPermission) {
            delay(450L)
            if (autoLoopListening && !userStoppedManually && !isListening) {
                startListening()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            userStoppedManually = true
            runCatching { recognizerInstance?.destroy() }
            recognizerInstance = null
            VoiceAnnouncer.stop()
        }
    }

    LaunchedEffect(Unit) {
        runCatching { rootFocusRequester.requestFocus() }
    }

    fun toggleListeningFromHardware() {
        if (PreferencesManager.isHapticFeedbackEnabled(context)) {
            runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        }
        if (isListening) {
            stopListening()
        } else if (hasAudioPermission) {
            startListening()
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "earbud_mic_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val activeStealthTags = remember(stealthSettings) {
        buildList {
            if (stealthSettings.wakeWordEnabled) add("Wake: \"${stealthSettings.wakeWord}\"")
            if (stealthSettings.strictPrefixEnabled) add("Strict Prefix")
            if (stealthSettings.silentOnFailEnabled) add("Silent Fail")
            if (stealthSettings.ultraShortWhisperEnabled) add("Ultra-Short")
            if (stealthSettings.volumeTriggerEnabled) add("Vol/Earbud Btn")
        }
    }

    Dialog(
        onDismissRequest = {
            if (isPocketBlackActive) {
                isPocketBlackActive = false
            } else {
                stopListening()
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(rootFocusRequester)
                .focusable()
                .onPreviewKeyEvent { keyEvent ->
                    if (!stealthSettings.volumeTriggerEnabled) return@onPreviewKeyEvent false
                    val native = keyEvent.nativeKeyEvent
                    val isTriggerKey = native.keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
                        native.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
                        native.keyCode == KeyEvent.KEYCODE_HEADSETHOOK ||
                        native.keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                    if (isTriggerKey && keyEvent.type == KeyEventType.KeyDown && native.repeatCount == 0) {
                        toggleListeningFromHardware()
                        true
                    } else if (isTriggerKey && keyEvent.type == KeyEventType.KeyUp) {
                        true
                    } else {
                        false
                    }
                }
        ) {
            if (isPocketBlackActive) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .combinedClickable(
                            onClick = {},
                            onDoubleClick = { isPocketBlackActive = false },
                            onLongClick = { isPocketBlackActive = false }
                        )
                        .testTag("earbud_pocket_black_overlay")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.alpha(0.24f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .scale(if (isListening) pulseScale else 1f)
                                .clip(CircleShape)
                                .background(if (isListening) Color(0xFF10B981) else Color(0xFF3F3F46))
                        )
                        Text(
                            text = if (isUrdu) "باہر نکلنے کے لیے دو بار ٹیپ یا دبا کر رکھیں"
                            else "Double-tap or hold to exit",
                            fontSize = 11.sp,
                            color = Color(0xFF52525B),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("earbud_voice_gb_dialog")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0284C7), EmeraldPrimary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Headset,
                                contentDescription = "Earbud Voice GB",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isUrdu) "ایئربڈ وائس GB چیک" else "Earbud Voice GB",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isUrdu) "100% مفت • کوئی API یا بلنگ نہیں" else "100% Free • Offline • Zero API",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldPrimary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (stealthSettings.pocketBlackEnabled) {
                            IconButton(
                                onClick = {
                                    isPocketBlackActive = true
                                    runCatching { rootFocusRequester.requestFocus() }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("earbud_pocket_black_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DarkMode,
                                    contentDescription = "Pocket Black Screen Mode",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                stopListening()
                                onDismiss()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("earbud_voice_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Live Earbud Output Badge
                val ebColor = if (earbudStatus.isConnected) EmeraldPrimary else GoldAccent
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ebColor.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, ebColor.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { refreshEarbuds() }
                        .testTag("earbud_connection_badge")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ebColor)
                            )
                            Text(
                                text = if (isUrdu) earbudStatus.labelUr else earbudStatus.labelEn,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ebColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = if (isUrdu) "ریفریش" else "Tap to check",
                            fontSize = 9.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Active Admin Stealth Guard Badges
                if (activeStealthTags.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        activeStealthTags.forEach { badge ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EmeraldPrimary.copy(alpha = 0.10f),
                                border = BorderStroke(0.8.dp, EmeraldPrimary.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = badge,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Smart Discreet Toggles Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = discreetOnlyGb,
                        onClick = { discreetOnlyGb = !discreetOnlyGb },
                        label = { Text(if (isUrdu) "🤫 صرف GB بولے" else "🤫 GB Only Whisper", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.16f),
                            selectedLabelColor = EmeraldPrimary
                        ),
                        modifier = Modifier.testTag("earbud_discreet_chip")
                    )
                    FilterChip(
                        selected = earbudsOnlySafety,
                        onClick = {
                            earbudsOnlySafety = !earbudsOnlySafety
                            refreshEarbuds()
                        },
                        label = { Text(if (isUrdu) "🎧 صرف ایئربڈز" else "🎧 Earbuds Only", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan.copy(alpha = 0.16f),
                            selectedLabelColor = Color(0xFF0284C7)
                        ),
                        modifier = Modifier.testTag("earbud_only_chip")
                    )
                    FilterChip(
                        selected = autoLoopListening,
                        onClick = { autoLoopListening = !autoLoopListening },
                        label = { Text(if (isUrdu) "🔁 لگاتار سنیں" else "🔁 Auto-Loop", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldAccent.copy(alpha = 0.18f),
                            selectedLabelColor = Color(0xFFB45309)
                        ),
                        modifier = Modifier.testTag("earbud_autoloop_chip")
                    )
                }

                // Big Mic Button
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(92.dp)
                    ) {
                        if (isListening) {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(EmeraldPrimary.copy(alpha = 0.22f))
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isListening) Color(0xFFDC2626) else EmeraldPrimary
                                )
                                .border(2.5.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                                .clickable {
                                    if (isListening) {
                                        stopListening()
                                    } else if (hasAudioPermission) {
                                        startListening()
                                    } else {
                                        audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                                .testTag("earbud_voice_mic_btn")
                        ) {
                            Icon(
                                imageVector = if (isListening) Icons.Default.Stop else if (hasAudioPermission) Icons.Default.Mic else Icons.Default.MicOff,
                                contentDescription = if (isListening) "Stop listening" else "Start listening",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    if (lastTranscript.isNotBlank()) {
                        Text(
                            text = "Heard: \"$lastTranscript\"",
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Instant GB Answer Card
                currentResult?.let { res ->
                    val cardAccent = when (res.matchKind) {
                        SpokenGbMatchKind.EXACT,
                        SpokenGbMatchKind.PREFIX_UNIQUE_GB -> EmeraldPrimary
                        SpokenGbMatchKind.PREFIX_MULTI_GB -> GoldAccent
                        SpokenGbMatchKind.HEURISTIC -> Color(0xFF0284C7)
                        SpokenGbMatchKind.IGNORED_CHATTER -> MaterialTheme.colorScheme.onSurfaceVariant
                        SpokenGbMatchKind.NOT_FOUND -> Color(0xFFDC2626)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cardAccent.copy(alpha = 0.11f),
                        border = BorderStroke(1.2.dp, cardAccent.copy(alpha = 0.50f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("earbud_voice_result_card")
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = res.normalizedCode.ifBlank { "—" },
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = res.headlineGb,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black,
                                        color = cardAccent
                                    )
                                    if (res.confidencePercent > 0) {
                                        Text(
                                            text = if (isUrdu) "${res.confidencePercent}% میچ • ${if (discreetOnlyGb) res.whisperTextUr else res.fullTextUr}"
                                            else "${res.confidencePercent}% match • ${if (discreetOnlyGb) res.whisperTextEn else res.fullTextEn}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { speakResultAndMaybeLoop(res, allowRestart = false) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("earbud_repeat_whisper_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Repeat in Earbuds",
                                        tint = cardAccent
                                    )
                                }
                            }

                            res.primaryChip?.let { chip ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            stopListening()
                                            onSelectDecodedCode(chip.partNumber)
                                            onDismiss()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isUrdu) "تفصیل" else "Inspect", fontSize = 11.5.sp)
                                    }
                                    if (!res.isRamOnly && chip.scrapValuePkr > 0.0) {
                                        Button(
                                            onClick = {
                                                stopListening()
                                                onAddToBill(chip)
                                                onDismiss()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("+ Bill (Rs. ${chip.scrapValuePkr.toInt()})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick-Test Input & Sample Short Codes (works even without mic!)
                OutlinedTextField(
                    value = manualInput,
                    onValueChange = { manualInput = it },
                    placeholder = {
                        Text(
                            if (stealthSettings.wakeWordEnabled) {
                                if (isUrdu) "ٹیسٹ لکھیں (مثلاً: ${stealthSettings.wakeWord} KMQE6)"
                                else "Test (e.g. ${stealthSettings.wakeWord} KMQE6)"
                            } else {
                                if (isUrdu) "ٹیسٹ کوڈ لکھیں (مثلاً: kay em 8 v)"
                                else "Test spoken code (e.g. kay em 8 v, KMQE6)"
                            },
                            fontSize = 11.5.sp
                        )
                    },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (manualInput.isNotBlank()) {
                                    resolveAndAnnounce(manualInput, allowRestart = false)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("earbud_test_submit_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Speak GB", tint = EmeraldPrimary)
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        if (manualInput.isNotBlank()) {
                            resolveAndAnnounce(manualInput, allowRestart = false)
                        }
                    }),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("earbud_test_code_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("KMQE6", "KM8V", "KLUDG", "H9HQ", "KLMAG").forEach { sample ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    manualInput = sample
                                    resolveAndAnnounce(sample, allowRestart = false, isSampleTap = true)
                                }
                                .testTag("earbud_sample_${sample.lowercase()}")
                        ) {
                            Text(
                                text = sample,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
                }
            }
        }
    }
}
