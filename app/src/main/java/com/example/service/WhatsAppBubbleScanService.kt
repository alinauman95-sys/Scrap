package com.example.service

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.os.Looper
import android.util.DisplayMetrics
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.IntentCompat
import com.example.R
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcScanResult
import com.example.data.repository.IcScannerEngine
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.QuickIcSearchActivity
import com.example.util.QuickAccessContract
import com.example.util.VoiceAnnouncer
import com.example.util.WhatsAppOverlayHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

/**
 * Foreground MediaProjection + WindowManager Floating Bubble Service.
 * Lets users scan any WhatsApp board/IC image directly on screen without leaving WhatsApp.
 * Runs 100% offline using on-device ML Kit OCR (zero API, zero billing).
 */
class WhatsAppBubbleScanService : Service() {

    companion object {
        private const val TAG = "WaBubbleScanService"
        const val ACTION_START_CAPTURE = "com.example.action.START_WA_BUBBLE_CAPTURE"
        const val ACTION_STOP = "com.example.action.STOP_WA_BUBBLE"
        const val EXTRA_RESULT_CODE = "extra_wa_result_code"
        const val EXTRA_RESULT_DATA = "extra_wa_result_data"

        private const val CHANNEL_ID = "wa_floating_scanner_channel"
        private const val NOTIF_ID = 4188
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null

    private var captureWidth = 720
    private var captureHeight = 1280
    private var captureDpi = DisplayMetrics.DENSITY_HIGH

    private val capturePending = AtomicBoolean(false)
    @Volatile
    private var pendingFrameDeferred: CompletableDeferred<Bitmap?>? = null
    @Volatile
    private var isScanningNow = false

    private var bubbleRootView: LinearLayout? = null
    private var bubbleLayoutParams: WindowManager.LayoutParams? = null
    private var resultCardView: LinearLayout? = null
    private var compositorNudgeView: View? = null

    private var txtHeadline: TextView? = null
    private var txtChipCode: TextView? = null
    private var txtPrice: TextView? = null
    private var txtStealth: TextView? = null
    private var txtBreakdown: TextView? = null
    private var btnSpeak: TextView? = null
    private var btnCopy: TextView? = null
    private var btnAutoSpeak: TextView? = null
    private var statusBadge: TextView? = null

    private var lastDisplayModel: WhatsAppOverlayHelper.WhatsAppOverlayDisplayModel? = null

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            mainHandler.post {
                cleanupAndStop()
            }
        }

        override fun onCapturedContentResize(width: Int, height: Int) {
            if (width <= 0 || height <= 0) return
            val scaled = computeScaledCaptureSize(width, height)
            if (scaled.first == captureWidth && scaled.second == captureHeight) return
            mainHandler.post {
                recreateVirtualDisplaySurface(scaled.first, scaled.second)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        val wm = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        if (wm == null) {
            stopSelf()
            return
        }
        windowManager = wm
        runCatching { ScrapRepository.initLocal(applicationContext) }
        runCatching {
            IcDecoderEngine.initFromAssets(applicationContext)
            IcDecoderEngine.warmUpCache()
        }
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!::windowManager.isInitialized) {
            stopSelf()
            return START_NOT_STICKY
        }
        val action = intent?.action
        if (action == ACTION_STOP) {
            cleanupAndStop()
            return START_NOT_STICKY
        }

        if (action == ACTION_START_CAPTURE) {
            val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
            val resultData = IntentCompat.getParcelableExtra(intent, EXTRA_RESULT_DATA, Intent::class.java)
            if (resultCode != Activity.RESULT_OK || resultData == null || !WhatsAppOverlayHelper.canDrawOverlaysCompat(this)) {
                stopSelf()
                return START_NOT_STICKY
            }
            val notification = buildOngoingNotification()
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            } else {
                0
            }
            val started = runCatching {
                ServiceCompat.startForeground(this, NOTIF_ID, notification, fgsType)
            }.onFailure { err ->
                Log.e(TAG, "Unable to start mediaProjection foreground service", err)
            }.isSuccess
            if (!started) {
                Toast.makeText(this, "Screen scanner permission required. Please try again.", Toast.LENGTH_SHORT).show()
                cleanupAndStop()
                return START_NOT_STICKY
            }
            startProjectionAndOverlay(resultCode, resultData)
        } else {
            stopSelf()
        }

        return START_NOT_STICKY
    }

    private fun startProjectionAndOverlay(resultCode: Int, resultData: Intent) {
        tearDownProjectionOnly()

        val manager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
        val projection = runCatching { manager?.getMediaProjection(resultCode, resultData) }.getOrNull()
        if (projection == null) {
            Toast.makeText(this, "Could not start screen scanner. Please try again.", Toast.LENGTH_SHORT).show()
            cleanupAndStop()
            return
        }

        val thread = HandlerThread("WaOcrCaptureThread").apply { start() }
        captureThread = thread
        captureHandler = Handler(thread.looper)

        mediaProjection = projection
        projection.registerCallback(projectionCallback, captureHandler)

        val (rawW, rawH, dpi) = resolveDisplayBounds()
        captureDpi = dpi
        val (scaledW, scaledH) = computeScaledCaptureSize(rawW, rawH)
        captureWidth = scaledW
        captureHeight = scaledH

        val reader = createConfiguredImageReader(captureWidth, captureHeight)
        imageReader = reader
        virtualDisplay = projection.createVirtualDisplay(
            "MalikIcWhatsAppScanner",
            captureWidth,
            captureHeight,
            captureDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            captureHandler
        )

        showFloatingBubbleOverlay()
        WhatsAppOverlayHelper.setBubbleRunning(true)
        val isUrdu = PreferencesManager.getAppLanguage(this) == "ur"
        Toast.makeText(
            this,
            if (isUrdu) "واٹس ایپ اسکینر تیار ہے! فوٹو کھول کر 🔍 Scan دبائیں" else "WhatsApp Bubble Ready! Open a board pic & tap 🔍 Scan",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun createConfiguredImageReader(width: Int, height: Int): ImageReader {
        val reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        reader.setOnImageAvailableListener({ r ->
            val img = runCatching { r.acquireLatestImage() }.getOrNull() ?: return@setOnImageAvailableListener
            try {
                if (capturePending.compareAndSet(true, false)) {
                    val bmp = convertImageToBitmap(img)
                    pendingFrameDeferred?.complete(bmp)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Frame capture conversion error: ${e.message}")
                pendingFrameDeferred?.complete(null)
            } finally {
                runCatching { img.close() }
            }
        }, captureHandler)
        return reader
    }

    private fun recreateVirtualDisplaySurface(newW: Int, newH: Int) {
        if (virtualDisplay == null || mediaProjection == null) return
        val oldReader = imageReader
        captureWidth = newW
        captureHeight = newH
        val newReader = createConfiguredImageReader(newW, newH)
        imageReader = newReader
        runCatching {
            virtualDisplay?.resize(newW, newH, captureDpi)
            virtualDisplay?.surface = newReader.surface
        }
        runCatching { oldReader?.close() }
    }

    private fun convertImageToBitmap(image: android.media.Image): Bitmap? {
        val planes = image.planes
        if (planes.isEmpty()) return null
        val buffer = planes[0].buffer
        val pixelStride = planes[0].pixelStride
        val rowStride = planes[0].rowStride
        if (pixelStride <= 0 || image.width <= 0 || image.height <= 0) return null
        val rowPadding = (rowStride - pixelStride * image.width).coerceAtLeast(0)
        val paddedWidth = image.width + rowPadding / pixelStride
        if (paddedWidth < image.width) return null
        val paddedBitmap = Bitmap.createBitmap(paddedWidth, image.height, Bitmap.Config.ARGB_8888)
        return try {
            buffer.rewind()
            paddedBitmap.copyPixelsFromBuffer(buffer)
            if (paddedWidth == image.width) {
                paddedBitmap
            } else {
                val cropped = Bitmap.createBitmap(paddedBitmap, 0, 0, image.width, image.height)
                paddedBitmap.recycle()
                cropped
            }
        } catch (e: Exception) {
            paddedBitmap.recycle()
            Log.w(TAG, "Failed to convert captured frame to bitmap: ${e.message}")
            null
        }
    }

    private fun resolveDisplayBounds(): Triple<Int, Int, Int> {
        val dpi = resources.displayMetrics.densityDpi.coerceAtLeast(DisplayMetrics.DENSITY_MEDIUM)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.maximumWindowMetrics.bounds
            if (bounds.width() > 0 && bounds.height() > 0) {
                return Triple(bounds.width(), bounds.height(), dpi)
            }
        }
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay.getRealMetrics(metrics)
        return Triple(metrics.widthPixels.coerceAtLeast(720), metrics.heightPixels.coerceAtLeast(1280), dpi)
    }

    private fun computeScaledCaptureSize(rawW: Int, rawH: Int): Pair<Int, Int> {
        val maxSide = maxOf(rawW, rawH)
        val scale = if (maxSide > 1440) 1440f / maxSide.toFloat() else 1f
        val w = (rawW * scale).toInt().coerceAtLeast(240)
        val h = (rawH * scale).toInt().coerceAtLeast(320)
        return (w - (w % 2)) to (h - (h % 2))
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showFloatingBubbleOverlay() {
        removeOverlayViews()

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        // 1px compositor nudge helper (ensures SurfaceFlinger emits a frame on static WhatsApp images)
        val nudge = View(this).apply { setBackgroundColor(Color.TRANSPARENT) }
        val nudgeParams = WindowManager.LayoutParams(
            1, 1, overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }
        runCatching { windowManager.addView(nudge, nudgeParams) }
        compositorNudgeView = nudge

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
        }

        // Floating Pill Row (Draggable + 1-Tap Scan + Close X)
        val pillBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(24).toFloat()
            setColor(Color.parseColor("#EE064E3B"))
            setStroke(dpToPx(1), Color.parseColor("#34D399"))
        }

        val pillRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = pillBg
            elevation = dpToPx(8).toFloat()
            setPadding(dpToPx(12), dpToPx(4), dpToPx(6), dpToPx(4))
        }

        val scanLabel = TextView(this).apply {
            text = "🔍 GB Scan"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.DEFAULT_BOLD
            minHeight = dpToPx(48)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(4), 0, dpToPx(8), 0)
        }
        statusBadge = scanLabel

        val clipBtn = TextView(this).apply {
            text = "📋"
            setTextColor(Color.parseColor("#A7F3D0"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            minWidth = dpToPx(44)
            minHeight = dpToPx(48)
            gravity = Gravity.CENTER
            contentDescription = "Check Copied IC Code"
            setOnClickListener { triggerClipboardCheck() }
        }

        val stopBtn = TextView(this).apply {
            text = "✕"
            setTextColor(Color.parseColor("#FCA5A5"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            minWidth = dpToPx(44)
            minHeight = dpToPx(48)
            gravity = Gravity.CENTER
            contentDescription = "Stop WhatsApp Bubble"
            setOnClickListener { cleanupAndStop() }
        }

        pillRow.addView(scanLabel)
        pillRow.addView(clipBtn)
        pillRow.addView(stopBtn)

        // Compact Floating Result Card (initially hidden)
        val cardBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(16).toFloat()
            setColor(Color.parseColor("#F50F172A"))
            setStroke(dpToPx(1), Color.parseColor("#10B981"))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg
            elevation = dpToPx(10).toFloat()
            setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10))
            visibility = View.GONE
        }
        val cardLp = LinearLayout.LayoutParams(dpToPx(296), LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dpToPx(8)
        }

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val headerTitle = TextView(this).apply {
            text = "MALIK IC • WHATSAPP SCAN"
            setTextColor(Color.parseColor("#94A3B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val autoSpeakToggle = TextView(this).apply {
            minHeight = dpToPx(36)
            gravity = Gravity.CENTER_VERTICAL
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4))
            val updateLabel = { enabled: Boolean ->
                text = if (enabled) "🎧 Auto-Speak ON" else "🔇 Auto-Speak OFF"
                setTextColor(if (enabled) Color.parseColor("#34D399") else Color.parseColor("#94A3B8"))
            }
            updateLabel(PreferencesManager.isWhatsAppBubbleAutoSpeak(this@WhatsAppBubbleScanService))
            setOnClickListener {
                val next = !PreferencesManager.isWhatsAppBubbleAutoSpeak(this@WhatsAppBubbleScanService)
                PreferencesManager.setWhatsAppBubbleAutoSpeak(this@WhatsAppBubbleScanService, next)
                updateLabel(next)
            }
        }
        btnAutoSpeak = autoSpeakToggle

        val collapseBtn = TextView(this).apply {
            text = "—"
            setTextColor(Color.parseColor("#CBD5E1"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            minWidth = dpToPx(40)
            minHeight = dpToPx(40)
            gravity = Gravity.CENTER
            setOnClickListener { resultCardView?.visibility = View.GONE }
        }
        headerRow.addView(headerTitle)
        headerRow.addView(autoSpeakToggle)
        headerRow.addView(collapseBtn)

        val headlineTv = TextView(this).apply {
            setTextColor(Color.parseColor("#34D399"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dpToPx(4), 0, dpToPx(2))
        }
        val chipCodeTv = TextView(this).apply {
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.MONOSPACE
        }
        val priceTv = TextView(this).apply {
            setTextColor(Color.parseColor("#FDE047"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15.5f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dpToPx(4), 0, dpToPx(2))
        }
        val stealthTv = TextView(this).apply {
            setTextColor(Color.parseColor("#FBBF24"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
            typeface = Typeface.DEFAULT_BOLD
            visibility = View.GONE
        }
        val breakdownTv = TextView(this).apply {
            setTextColor(Color.parseColor("#CBD5E1"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            setPadding(0, dpToPx(4), 0, dpToPx(8))
        }

        val actionsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        fun makeActionChip(label: String, bgHex: String, textHex: String, onClick: () -> Unit): TextView {
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(10).toFloat()
                setColor(Color.parseColor(bgHex))
            }
            return TextView(this).apply {
                text = label
                setTextColor(Color.parseColor(textHex))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = Typeface.DEFAULT_BOLD
                background = bg
                minHeight = dpToPx(44)
                gravity = Gravity.CENTER
                setPadding(dpToPx(8), dpToPx(6), dpToPx(8), dpToPx(6))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = dpToPx(5)
                }
                setOnClickListener { onClick() }
            }
        }

        val speakBtn = makeActionChip("🔊 Speak", "#1E293B", "#34D399") {
            val speech = lastDisplayModel?.speechText.orEmpty()
            if (speech.isNotBlank()) {
                val isUrdu = PreferencesManager.getAppLanguage(this) == "ur"
                VoiceAnnouncer.speak(this, speech, preferUrdu = isUrdu)
            }
        }
        val copyBtn = makeActionChip("📋 Copy", "#1E293B", "#38BDF8") {
            val txt = lastDisplayModel?.copyText.orEmpty()
            if (txt.isNotBlank()) {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Malik IC WhatsApp Scan", txt))
                Toast.makeText(this, "Copied: $txt", Toast.LENGTH_SHORT).show()
            }
        }
        val quickBtn = makeActionChip("🔤 3-4 Char", "#1E293B", "#FDE047") {
            val popupIntent = Intent(this, QuickIcSearchActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                val part = lastDisplayModel?.detectedPartNumber.orEmpty()
                if (part.isNotBlank()) {
                    putExtra(com.example.util.QuickAccessContract.EXTRA_PRESET_IC, part)
                }
            }
            runCatching { startActivity(popupIntent) }.onFailure {
                Toast.makeText(this, "Could not open Quick IC Search", Toast.LENGTH_SHORT).show()
            }
        }
        val rescanBtn = makeActionChip("↻ Scan", "#059669", "#FFFFFF") {
            triggerScreenScan()
        }.apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = 0
        }

        btnSpeak = speakBtn
        btnCopy = copyBtn
        txtHeadline = headlineTv
        txtChipCode = chipCodeTv
        txtPrice = priceTv
        txtStealth = stealthTv
        txtBreakdown = breakdownTv
        resultCardView = card

        actionsRow.addView(speakBtn)
        actionsRow.addView(copyBtn)
        actionsRow.addView(quickBtn)
        actionsRow.addView(rescanBtn)

        card.addView(headerRow)
        card.addView(headlineTv)
        card.addView(chipCodeTv)
        card.addView(priceTv)
        card.addView(stealthTv)
        card.addView(breakdownTv)
        card.addView(actionsRow)

        container.addView(pillRow)
        container.addView(card, cardLp)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dpToPx(12)
            y = dpToPx(110)
        }

        // Draggable + Tap to Scan on the pill label
        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var isDrag = false
        val slopPx = dpToPx(8)

        scanLabel.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    isDrag = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (touchX - event.rawX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > slopPx || abs(dy) > slopPx) {
                        isDrag = true
                        params.x = (initialX + dx).coerceAtLeast(0)
                        params.y = (initialY + dy).coerceAtLeast(dpToPx(24))
                        runCatching { windowManager.updateViewLayout(container, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!isDrag) {
                        triggerScreenScan()
                    }
                    true
                }
                else -> false
            }
        }

        bubbleRootView = container
        bubbleLayoutParams = params
        runCatching { windowManager.addView(container, params) }
    }

    private fun triggerClipboardCheck() {
        val rawClip = runCatching {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty()
        }.getOrDefault("")

        val extractedCode = QuickAccessContract.extractBestIcCodeFromText(rawClip)
        if (extractedCode.isBlank()) {
            // Android 10+ restricts background clipboard reads without focus:
            // fall back cleanly to our translucent focused popup with EXTRA_AUTO_PASTE.
            val popupIntent = Intent(this, QuickIcSearchActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickAccessContract.EXTRA_AUTO_PASTE, true)
            }
            runCatching { startActivity(popupIntent) }.onFailure {
                Toast.makeText(this, "Copy an IC code first", Toast.LENGTH_SHORT).show()
            }
            return
        }

        val isUrdu = PreferencesManager.getAppLanguage(this) == "ur"
        val decoded = IcDecoderEngine.applyLiveRates(IcDecoderEngine.decode(extractedCode))
        val isUnverified = IcDecoderEngine.isUnverifiedChip(decoded)
        val isAdminActive = runCatching {
            ScrapRepository.isAuthorizedAdminEmail(Firebase.auth.currentUser?.email)
        }.getOrDefault(false)
        val stealthOn = isAdminActive && PreferencesManager.isStealthModeEnabled(this)
        val stealthPct = PreferencesManager.getStealthMarginPercent(this)

        val displayModel = if (!isUnverified) {
            WhatsAppOverlayHelper.buildOverlayDisplayModel(
                result = IcScanResult.Verified(
                    partNumber = decoded.partNumber,
                    decodedChip = decoded,
                    confidence = "VERIFIED (CLIPBOARD)",
                    method = "Clipboard Quick-Check (100% Offline)"
                ),
                isUrdu = isUrdu,
                stealthActive = stealthOn,
                stealthMarginPct = stealthPct
            )
        } else {
            WhatsAppOverlayHelper.WhatsAppOverlayDisplayModel(
                found = false,
                capacityHeadline = if (isUrdu) "تصدیق نہیں ہوئی: $extractedCode" else "Unverified: $extractedCode",
                chipCodeLine = extractedCode,
                priceLine = "",
                stealthOfferLine = null,
                chipsBreakdown = if (isUrdu) {
                    "آف لائن لسٹ میں نہیں ملا — 3-4 Char بٹن سے آن لائن چیک کریں۔"
                } else {
                    "Not in offline database — tap 3-4 Char to verify online."
                },
                speechText = "",
                copyText = extractedCode,
                detectedPartNumber = extractedCode
            )
        }

        renderScanResult(displayModel)
        if (displayModel.found &&
            displayModel.speechText.isNotBlank() &&
            PreferencesManager.isWhatsAppBubbleAutoSpeak(this)
        ) {
            VoiceAnnouncer.speak(this, displayModel.speechText, preferUrdu = isUrdu)
        }
    }

    private fun triggerScreenScan() {
        if (isScanningNow) return
        if (mediaProjection == null || imageReader == null) {
            cleanupAndStop()
            return
        }
        isScanningNow = true
        statusBadge?.text = "⏳ Scanning..."

        serviceScope.launch {
            var captured: Bitmap? = null
            try {
                // Hide overlay briefly so WhatsApp board photo underneath is completely unobstructed
                bubbleRootView?.visibility = View.INVISIBLE
                delay(80L)

                captured = captureNextScreenFrame()

                bubbleRootView?.visibility = View.VISIBLE
                showScanningProgressCard()

                if (captured == null) {
                    val isUrdu = PreferencesManager.getAppLanguage(this@WhatsAppBubbleScanService) == "ur"
                    renderScanResult(
                        WhatsAppOverlayHelper.WhatsAppOverlayDisplayModel(
                            found = false,
                            capacityHeadline = if (isUrdu) "اسکرین فریم نہیں ملا" else "Screen Frame Busy",
                            chipCodeLine = "Tap ↻ Scan again cleanly",
                            priceLine = "",
                            stealthOfferLine = null,
                            chipsBreakdown = "Android screen capture returned empty buffer.",
                            speechText = "",
                            copyText = "",
                            detectedPartNumber = ""
                        )
                    )
                } else {
                    val scanResult = IcScannerEngine.scanFullScreenWhatsAppBitmap(captured)
                    val isUrdu = PreferencesManager.getAppLanguage(this@WhatsAppBubbleScanService) == "ur"
                    val isAdminActive = runCatching {
                        val user = Firebase.auth.currentUser
                        ScrapRepository.isAuthorizedAdminEmail(user?.email)
                    }.getOrDefault(false)
                    val stealthOn = isAdminActive && PreferencesManager.isStealthModeEnabled(this@WhatsAppBubbleScanService)
                    val stealthPct = PreferencesManager.getStealthMarginPercent(this@WhatsAppBubbleScanService)

                    val displayModel = WhatsAppOverlayHelper.buildOverlayDisplayModel(
                        result = scanResult,
                        isUrdu = isUrdu,
                        stealthActive = stealthOn,
                        stealthMarginPct = stealthPct
                    )
                    renderScanResult(displayModel)

                    if (displayModel.found &&
                        displayModel.speechText.isNotBlank() &&
                        PreferencesManager.isWhatsAppBubbleAutoSpeak(this@WhatsAppBubbleScanService)
                    ) {
                        VoiceAnnouncer.speak(
                            this@WhatsAppBubbleScanService,
                            displayModel.speechText,
                            preferUrdu = isUrdu
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Bubble screen scan failed", e)
                bubbleRootView?.visibility = View.VISIBLE
            } finally {
                if (captured != null && !captured.isRecycled) {
                    captured.recycle()
                }
                statusBadge?.text = "🔍 GB Scan"
                isScanningNow = false
            }
        }
    }

    private suspend fun captureNextScreenFrame(): Bitmap? = withContext(Dispatchers.IO) {
        val deferred = CompletableDeferred<Bitmap?>()
        pendingFrameDeferred = deferred
        capturePending.set(true)

        // Ensure SurfaceFlinger pushes a compositor frame even if WhatsApp image is static
        mainHandler.post {
            compositorNudgeView?.let { v ->
                v.alpha = if (v.alpha > 0f) 0f else 0.01f
                v.invalidate()
            }
        }

        val frame = withTimeoutOrNull(1400L) {
            deferred.await()
        }
        capturePending.set(false)
        pendingFrameDeferred = null
        frame
    }

    private fun showScanningProgressCard() {
        txtHeadline?.text = "⏳ Scanning Board Photo..."
        txtChipCode?.text = "Reading eMCP / UFS / RAM Offline"
        txtPrice?.text = ""
        txtStealth?.visibility = View.GONE
        txtBreakdown?.text = ""
        btnSpeak?.visibility = View.GONE
        btnCopy?.visibility = View.GONE
        resultCardView?.visibility = View.VISIBLE
    }

    private fun renderScanResult(model: WhatsAppOverlayHelper.WhatsAppOverlayDisplayModel) {
        lastDisplayModel = model
        txtHeadline?.text = model.capacityHeadline
        txtHeadline?.setTextColor(
            Color.parseColor(if (model.found) "#34D399" else "#FBBF24")
        )
        txtChipCode?.text = model.chipCodeLine
        txtChipCode?.visibility = if (model.chipCodeLine.isNotBlank()) View.VISIBLE else View.GONE
        txtPrice?.text = model.priceLine
        txtPrice?.visibility = if (model.priceLine.isNotBlank()) View.VISIBLE else View.GONE

        if (!model.stealthOfferLine.isNullOrBlank()) {
            txtStealth?.text = model.stealthOfferLine
            txtStealth?.visibility = View.VISIBLE
        } else {
            txtStealth?.visibility = View.GONE
        }

        txtBreakdown?.text = model.chipsBreakdown
        txtBreakdown?.visibility = if (model.chipsBreakdown.isNotBlank()) View.VISIBLE else View.GONE

        btnSpeak?.visibility = if (model.speechText.isNotBlank()) View.VISIBLE else View.GONE
        btnCopy?.visibility = if (model.copyText.isNotBlank()) View.VISIBLE else View.GONE
        resultCardView?.visibility = View.VISIBLE
    }

    private fun tearDownProjectionOnly() {
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null
        runCatching { mediaProjection?.unregisterCallback(projectionCallback) }
        runCatching { mediaProjection?.stop() }
        mediaProjection = null
        captureThread?.quitSafely()
        captureThread = null
        captureHandler = null
    }

    private fun removeOverlayViews() {
        bubbleRootView?.let { v ->
            runCatching { windowManager.removeView(v) }
        }
        bubbleRootView = null
        bubbleLayoutParams = null
        resultCardView = null

        compositorNudgeView?.let { v ->
            runCatching { windowManager.removeView(v) }
        }
        compositorNudgeView = null
    }

    private fun cleanupAndStop() {
        WhatsAppOverlayHelper.setBubbleRunning(false)
        capturePending.set(false)
        pendingFrameDeferred?.complete(null)
        pendingFrameDeferred = null
        removeOverlayViews()
        tearDownProjectionOnly()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        WhatsAppOverlayHelper.setBubbleRunning(false)
        capturePending.set(false)
        pendingFrameDeferred?.complete(null)
        pendingFrameDeferred = null
        removeOverlayViews()
        tearDownProjectionOnly()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "WhatsApp Bubble GB Scanner",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Active while the Floating Bubble reads IC GB directly on WhatsApp photos."
                    setShowBadge(false)
                }
                manager.createNotificationChannel(ch)
            }
        }
    }

    private fun buildOngoingNotification(): Notification {
        val stopIntent = Intent(this, WhatsAppBubbleScanService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPi = PendingIntent.getService(
            this,
            8401,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isUrdu = PreferencesManager.getAppLanguage(this) == "ur"
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_widget_chip)
            .setContentTitle(if (isUrdu) "واٹس ایپ فلوٹنگ ببل آن ہے" else "WhatsApp Bubble GB Scanner Active")
            .setContentText(if (isUrdu) "واٹس ایپ تصویر پر 🔍 Scan دبائیں" else "Open any board pic on WhatsApp & tap 🔍 GB Scan")
            .setOngoing(true)
            .setSilent(true)
            .addAction(
                R.drawable.ic_widget_chip,
                if (isUrdu) "بند کریں" else "Stop Bubble",
                stopPi
            )
            .build()
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
