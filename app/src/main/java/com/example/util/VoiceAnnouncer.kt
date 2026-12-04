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
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingText: String? = null
    private var pendingPreferUrdu: Boolean = false

    fun speak(context: Context, text: String, preferUrdu: Boolean = false) {
        if (text.isBlank()) return
        val appContext = context.applicationContext

        if (tts == null) {
            pendingText = text
            pendingPreferUrdu = preferUrdu
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isInitialized = true
                    val queued = pendingText
                    val ur = pendingPreferUrdu
                    pendingText = null
                    if (!queued.isNullOrBlank()) {
                        speakInternal(queued, ur)
                    }
                } else {
                    Log.w(TAG, "TextToSpeech init failed with status=$status")
                }
            }
        } else if (isInitialized) {
            speakInternal(text, preferUrdu)
        } else {
            pendingText = text
            pendingPreferUrdu = preferUrdu
        }
    }

    private fun speakInternal(text: String, preferUrdu: Boolean) {
        val engine = tts ?: return
        try {
            val targetLocale = if (preferUrdu) Locale("ur", "PK") else Locale.US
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

    fun speakDecodedIc(context: Context, chip: DecodedIcChip, isUrdu: Boolean) {
        val capLabel = com.example.data.repository.IcDecoderEngine.getDisplayCapacityLabel(chip)
        val isRamOnly = com.example.data.repository.IcDecoderEngine.isDiscreteRamChip(chip) || chip.scrapValuePkr <= 0.0
        val capTypeLabel = if (isRamOnly) "ریم" else "اسٹوریج"
        val msg = if (isUrdu) {
            if (isRamOnly) {
                "آئی سی نمبر ${chip.partNumber}، کمپنی ${chip.manufacturer}، $capTypeLabel $capLabel ہے۔ موبائل بورڈ صرف اسٹوریج کے حساب سے بکتا ہے، ریم کی الگ قیمت نہیں۔"
            } else {
                "آئی سی نمبر ${chip.partNumber}، کمپنی ${chip.manufacturer}، $capTypeLabel $capLabel، اسکریپ ریٹ ${chip.scrapValuePkr.toInt()} روپے ہے۔"
            }
        } else {
            if (isRamOnly) {
                "Part number ${chip.partNumber}, ${chip.manufacturer}, $capLabel RAM. Mobile boards sell by storage only, no separate price for RAM."
            } else {
                "Part number ${chip.partNumber}, ${chip.manufacturer}, $capLabel ${chip.chipType}, scrap value ${chip.scrapValuePkr.toInt()} rupees."
            }
        }
        speak(context, msg, preferUrdu = isUrdu)
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {}
    }
}
