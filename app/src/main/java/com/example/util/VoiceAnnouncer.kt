package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.data.model.DecodedIcChip
import com.example.data.model.ScrapRateItem
import java.util.Locale

/**
 * 100% Free Offline Voice Announcement Engine powered by Android native TextToSpeech.
 * Zero internet required, zero API billing.
 */
object VoiceAnnouncer {

    private const val TAG = "VoiceAnnouncer"
    private val initLock = Any()
    @Volatile
    private var tts: TextToSpeech? = null
    @Volatile
    private var isInitialized = false
    @Volatile
    private var pendingAction: (() -> Unit)? = null

    private fun runWhenReady(context: Context, action: () -> Unit, onFailure: (() -> Unit)? = null) {
        val appContext = context.applicationContext ?: context
        val alreadyReady = synchronized(initLock) {
            when {
                isInitialized && tts != null -> true
                tts != null -> {
                    pendingAction = action
                    false
                }
                else -> {
                    pendingAction = action
                    try {
                        tts = TextToSpeech(appContext) { status ->
                            val queued = synchronized(initLock) {
                                if (status == TextToSpeech.SUCCESS) {
                                    isInitialized = true
                                    pendingAction.also { pendingAction = null }
                                } else {
                                    isInitialized = false
                                    pendingAction = null
                                    null
                                }
                            }
                            if (status == TextToSpeech.SUCCESS) {
                                queued?.invoke()
                            } else {
                                Log.w(TAG, "TextToSpeech init failed with status=$status")
                                onFailure?.invoke()
                            }
                        }
                    } catch (e: Exception) {
                        isInitialized = false
                        tts = null
                        pendingAction = null
                        Log.w(TAG, "TextToSpeech creation failed: ${e.message}")
                        onFailure?.invoke()
                    }
                    false
                }
            }
        }
        if (alreadyReady) {
            action()
        }
    }

    fun speak(context: Context, text: String, preferUrdu: Boolean = false) {
        if (text.isBlank()) return
        runWhenReady(context = context, action = {
            speakInternal(text, preferUrdu)
        })
    }

    private fun speakInternal(text: String, preferUrdu: Boolean) {
        val engine = tts ?: return
        try {
            engine.setOnUtteranceProgressListener(null)
            val targetLocale = if (preferUrdu) Locale.forLanguageTag("ur-PK") else Locale.US
            val availability = engine.isLanguageAvailable(targetLocale)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                engine.language = targetLocale
            } else {
                engine.language = Locale.US
            }
            engine.setSpeechRate(0.95f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "malik_ic_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.e(TAG, "Error speaking text: ${e.message}")
        }
    }

    fun speakScrapRate(context: Context, item: ScrapRateItem, cityName: String, isUrdu: Boolean) {
        val msg = if (isUrdu) {
            "$cityName منڈی میں ${item.urduName.ifBlank { item.name }} کا آج کا ریٹ ${item.pricePkr.toInt()} روپے فی ${item.unit} ہے۔"
        } else {
            "Today rate in $cityName Mandi for ${item.name} is ${item.pricePkr.toInt()} rupees per ${item.unit}."
        }
        speak(context, msg, preferUrdu = isUrdu)
    }

    fun speakLotTotal(context: Context, itemCount: Int, netPayablePkr: Double, isUrdu: Boolean) {
        val msg = if (isUrdu) {
            "کل $itemCount آئٹمز کا صافی بل ${netPayablePkr.toInt()} روپے ہے۔"
        } else {
            "Total net payable for $itemCount items is ${netPayablePkr.toInt()} Pakistani rupees."
        }
        speak(context, msg, preferUrdu = isUrdu)
    }

    fun speakDecodedIc(context: Context, chip: DecodedIcChip, isUrdu: Boolean, includeRate: Boolean = true) {
        val capLabel = com.example.data.repository.IcDecoderEngine.getDisplayCapacityLabel(chip)
        val isRamOnly = com.example.data.repository.IcDecoderEngine.isDiscreteRamChip(chip) || chip.scrapValuePkr <= 0.01
        val capTypeLabel = if (isRamOnly) "ریم" else "اسٹوریج"
        val msg = if (isUrdu) {
            if (isRamOnly) {
                "آئی سی نمبر ${chip.partNumber}، کمپنی ${chip.manufacturer}، $capTypeLabel $capLabel ہے۔ موبائل بورڈ صرف اسٹوریج کے حساب سے بکتا ہے، ریم کی الگ قیمت نہیں۔"
            } else if (!includeRate) {
                "آئی سی نمبر ${chip.partNumber}، کمپنی ${chip.manufacturer}، $capTypeLabel $capLabel ہے۔"
            } else {
                "آئی سی نمبر ${chip.partNumber}، کمپنی ${chip.manufacturer}، $capTypeLabel $capLabel، اسکریپ ریٹ ${chip.scrapValuePkr.toInt()} روپے ہے۔"
            }
        } else {
            if (isRamOnly) {
                "Part number ${chip.partNumber}, ${chip.manufacturer}, $capLabel RAM. Mobile boards sell by storage only, no separate price for RAM."
            } else if (!includeRate) {
                "Part number ${chip.partNumber}, ${chip.manufacturer}, $capLabel ${chip.chipType}."
            } else {
                "Part number ${chip.partNumber}, ${chip.manufacturer}, $capLabel ${chip.chipType}, scrap value ${chip.scrapValuePkr.toInt()} rupees."
            }
        }
        speak(context, msg, preferUrdu = isUrdu)
    }

    fun speakToEarbuds(
        context: Context,
        text: String,
        preferUrdu: Boolean = false,
        earbudsOnly: Boolean = false,
        speechRate: Float = 1.05f,
        onDone: (() -> Unit)? = null
    ) {
        if (text.isBlank()) {
            onDone?.invoke()
            return
        }
        if (earbudsOnly && !SpokenIcCodeMatcher.getEarbudConnectionStatus(context).isConnected) {
            onDone?.invoke()
            return
        }
        val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
        val utteranceId = "malik_earbud_${System.currentTimeMillis()}"

        val executeSpeak: () -> Unit = {
            val engine = tts
            if (engine == null) {
                mainHandler.post { onDone?.invoke() }
            } else {
                try {
                    engine.setAudioAttributes(
                        android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    engine.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                        override fun onStart(id: String?) {}
                        override fun onDone(id: String?) {
                            if (id == utteranceId) {
                                mainHandler.post { onDone?.invoke() }
                            }
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onError(id: String?) {
                            if (id == utteranceId) {
                                mainHandler.post { onDone?.invoke() }
                            }
                        }
                        override fun onError(id: String?, errorCode: Int) {
                            if (id == utteranceId) {
                                mainHandler.post { onDone?.invoke() }
                            }
                        }
                    })
                    val targetLocale = if (preferUrdu) Locale.forLanguageTag("ur-PK") else Locale.US
                    val availability = engine.isLanguageAvailable(targetLocale)
                    engine.language = if (availability >= TextToSpeech.LANG_AVAILABLE) targetLocale else Locale.US
                    engine.setSpeechRate(speechRate.coerceIn(0.7f, 1.5f))
                    engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                } catch (e: Exception) {
                    Log.e(TAG, "Error speaking to earbuds: ${e.message}")
                    mainHandler.post { onDone?.invoke() }
                }
            }
        }

        runWhenReady(
            context = context,
            action = executeSpeak,
            onFailure = { mainHandler.post { onDone?.invoke() } }
        )
    }

    fun stop() {
        try {
            pendingAction = null
            tts?.stop()
        } catch (_: Exception) {}
    }

    fun shutdown() {
        val engine = synchronized(initLock) {
            pendingAction = null
            isInitialized = false
            tts.also { tts = null }
        }
        try {
            engine?.stop()
            engine?.shutdown()
        } catch (_: Exception) {}
    }
}
