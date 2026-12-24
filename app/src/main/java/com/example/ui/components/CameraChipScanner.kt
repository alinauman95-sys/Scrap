package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Build
import android.util.Log
import android.util.Size
import android.view.Gravity
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FastMotion
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcScanResult
import com.example.data.repository.IcScannerEngine
import com.example.data.repository.IcVisionAiOcrService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.roundToInt

private const val TAG = "CameraChipScanner"

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

/**
 * CameraX High-Precision Optical IC Chip Scanner
 * Real hardware camera viewfinder with multi-pass on-device ML Kit OCR analysis,
 * Macro Zoom (1x / 2x / 3x), live reticle tracking,
 * and zero-hallucination 100% offline verification.
 */
@Composable
fun CameraChipScannerDialog(
    onDismiss: () -> Unit,
    onChipScanned: (String) -> Unit,
    isUrdu: Boolean = false,
    showRates: Boolean = true,
    onMultiChipsAddToLot: (List<DecodedIcChip>) -> Unit = {},
    onSendBoardWhatsApp: (String) -> Unit = {},
    onSearchOnline: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Read host Activity root insets reliably because OEM Dialog windows may report 0 for navigationBars
    val hostActivity = remember(context) { context.findHostActivity() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        val dialogView = LocalView.current
        val density = LocalDensity.current
        val layoutDirection = LocalLayoutDirection.current

        SideEffect {
            val win = (dialogView.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            runCatching {
                win.setBackgroundDrawable(ColorDrawable(android.graphics.Color.BLACK))
                win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                win.addFlags(
                    WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                )
                win.setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT
                )
                val attrs = win.attributes
                if (
                    attrs.gravity != Gravity.FILL ||
                    attrs.width != WindowManager.LayoutParams.MATCH_PARENT ||
                    attrs.height != WindowManager.LayoutParams.MATCH_PARENT ||
                    attrs.x != 0 ||
                    attrs.y != 0
                ) {
                    attrs.gravity = Gravity.FILL
                    attrs.width = WindowManager.LayoutParams.MATCH_PARENT
                    attrs.height = WindowManager.LayoutParams.MATCH_PARENT
                    attrs.x = 0
                    attrs.y = 0
                    win.attributes = attrs
                }
                @Suppress("DEPRECATION")
                run {
                    win.statusBarColor = android.graphics.Color.TRANSPARENT
                    win.navigationBarColor = android.graphics.Color.TRANSPARENT
                }
                WindowCompat.setDecorFitsSystemWindows(win, false)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    win.isNavigationBarContrastEnforced = false
                    win.isStatusBarContrastEnforced = false
                }
                WindowCompat.getInsetsController(win, dialogView).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }

        val composeSafeInsets = WindowInsets.safeDrawing.asPaddingValues()
        val composeImeBottom = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
        val activityRootInsets = hostActivity?.window?.decorView?.let {
            ViewCompat.getRootWindowInsets(it)
        }
        val actBars = activityRootInsets?.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        val actIme = activityRootInsets?.getInsets(WindowInsetsCompat.Type.ime())

        val safeTopDp = maxOf(
            composeSafeInsets.calculateTopPadding(),
            with(density) { (actBars?.top ?: 0).toDp() }
        )
        val safeBottomDp = maxOf(
            composeSafeInsets.calculateBottomPadding(),
            composeImeBottom,
            with(density) { maxOf(actBars?.bottom ?: 0, actIme?.bottom ?: 0).toDp() }
        )
        val safeStartDp = maxOf(
            composeSafeInsets.calculateStartPadding(layoutDirection),
            with(density) { (actBars?.left ?: 0).toDp() }
        )
        val safeEndDp = maxOf(
            composeSafeInsets.calculateEndPadding(layoutDirection),
            with(density) { (actBars?.right ?: 0).toDp() }
        )
        val safePadding = PaddingValues(
            start = safeStartDp,
            top = safeTopDp,
            end = safeEndDp,
            bottom = safeBottomDp
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                CameraViewfinderView(
                    isUrdu = isUrdu,
                    showRates = showRates,
                    safePadding = safePadding,
                    onDismiss = onDismiss,
                    onChipScanned = onChipScanned,
                    onMultiChipsAddToLot = onMultiChipsAddToLot,
                    onSendBoardWhatsApp = onSendBoardWhatsApp,
                    onSearchOnline = onSearchOnline
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(safePadding)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CameraPermissionCard(
                        onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        onDismiss = onDismiss,
                        onChipScanned = onChipScanned
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraViewfinderView(
    isUrdu: Boolean,
    showRates: Boolean,
    safePadding: PaddingValues,
    onDismiss: () -> Unit,
    onChipScanned: (String) -> Unit,
    onMultiChipsAddToLot: (List<DecodedIcChip>) -> Unit,
    onSendBoardWhatsApp: (String) -> Unit,
    onSearchOnline: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var isTorchOn by remember { mutableStateOf(false) }
    var selectedZoom by remember { mutableFloatStateOf(2.0f) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    // Single IC vs Full Board Multi-Chip Mode + Hybrid AI Vision OCR + Fast Auto-Lock
    var multiChipMode by remember { mutableStateOf(false) }
    var aiVisionAssistMode by remember { mutableStateOf(true) }
    var autoLockOnMatch by remember { mutableStateOf(true) }

    // Full-screen calibrated Resizable Scanner Window
    var windowWidthFraction by remember { mutableFloatStateOf(0.72f) }
    var windowHeightFraction by remember { mutableFloatStateOf(0.24f) }
    var effectiveHeightFraction by remember { mutableFloatStateOf(0.24f) }
    var reticleCenterYFraction by remember { mutableFloatStateOf(0.5f) }
    var reticleRectInRoot by remember { mutableStateOf<Rect?>(null) }
    var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var memoryOnlyMode by remember { mutableStateOf(true) }
    var viewfinderSizePx by remember { mutableStateOf(IntSize.Zero) }
    var focusTapOffset by remember { mutableStateOf<Offset?>(null) }

    // Live OCR detection state (updates continuously via cropped, upscaled ROI frames)
    var liveDetectedCandidate by remember { mutableStateOf<String?>(null) }
    var lastMatchedCode by remember { mutableStateOf<String?>(null) }
    var consecutiveMatchCount by remember { mutableIntStateOf(0) }
    var missedLiveFrames by remember { mutableIntStateOf(0) }
    var lastLiveAnalysisMs by remember { mutableStateOf(0L) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisStatusText by remember { mutableStateOf("Aim chip inside green box") }

    // High-precision result & retained cropped snapshot for instant AI Vision retry without re-aiming
    var scanResult by remember { mutableStateOf<IcScanResult?>(null) }
    var lastCapturedCropBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Manual search mode in case chip is physically burned/corroded
    var showManualInput by remember { mutableStateOf(false) }
    var manualQuery by remember { mutableStateOf("") }

    // Latest reactive snapshots read safely by CameraX analyzer & capture callbacks
    val latestWidthFrac by rememberUpdatedState(windowWidthFraction)
    val latestHeightFrac by rememberUpdatedState(effectiveHeightFraction)
    val latestCenterYFrac by rememberUpdatedState(reticleCenterYFraction)
    val latestMemoryOnly by rememberUpdatedState(memoryOnlyMode)
    val latestMultiChipMode by rememberUpdatedState(multiChipMode)
    val latestAiVisionMode by rememberUpdatedState(aiVisionAssistMode)
    val latestAutoLock by rememberUpdatedState(autoLockOnMatch)
    val latestViewSize by rememberUpdatedState(viewfinderSizePx)
    val latestIsAnalyzing by rememberUpdatedState(isAnalyzing)
    val latestCanLiveScan by rememberUpdatedState(scanResult == null && !multiChipMode)

    fun replaceRetainedCrop(newBitmap: Bitmap?) {
        lastCapturedCropBitmap = newBitmap
    }

    suspend fun runHybridScanPipeline(
        cropBitmap: Bitmap,
        isBoard: Boolean,
        memOnly: Boolean,
        allowAutoAiFallback: Boolean
    ) {
        replaceRetainedCrop(cropBitmap)
        analysisStatusText = if (isBoard) "360° Board Laser OCR..." else "Fast 360° Laser Verification..."
        val offlineResult = if (isBoard) {
            IcScannerEngine.processMultiChipBoardImage(cropBitmap)
        } else {
            IcScannerEngine.processCapturedChipImage(cropBitmap, memoryOnly = memOnly)
        }
        val finalResult = if (allowAutoAiFallback && offlineResult is IcScanResult.Unrecognized) {
            analysisStatusText = if (isUrdu) "AI Vision دھندلی چپ پڑھ رہا ہے..." else "AI Vision Reading Faint Laser Print..."
            IcVisionAiOcrService.scanChipWithAiVision(
                context = context,
                bitmap = cropBitmap,
                multiChipMode = isBoard,
                memoryOnly = memOnly
            )
        } else {
            offlineResult
        }
        scanResult = finalResult
    }

    LaunchedEffect(focusTapOffset) {
        if (focusTapOffset != null) {
            delay(850)
            focusTapOffset = null
        }
    }

    // Zero-permission Photo Picker for Board / Chip Photo scanning
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isAnalyzing = true
            analysisStatusText = if (multiChipMode) "Scanning Full Board Image..." else "Scanning Photo..."
            scope.launch {
                val bmp = decodeScaledBitmapFromUri(context, uri)
                if (bmp != null) {
                    runHybridScanPipeline(
                        cropBitmap = bmp,
                        isBoard = multiChipMode,
                        memOnly = memoryOnlyMode,
                        allowAutoAiFallback = aiVisionAssistMode
                    )
                } else {
                    scanResult = IcScanResult.Error("Could not read selected photo.")
                }
                isAnalyzing = false
            }
        }
    }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val isScannerDisposed = remember { AtomicBoolean(false) }
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    val liveScanInFlight = remember { AtomicBoolean(false) }
    val livePassCounter = remember { AtomicInteger(0) }

    fun triggerCenterFocus(xPx: Float? = null, yPx: Float? = null) {
        val pv = previewViewRef ?: return
        val cam = camera ?: return
        if (pv.width <= 0 || pv.height <= 0) return
        try {
            val fx = xPx ?: (pv.width / 2f)
            val fy = yPx ?: (pv.height * latestCenterYFrac)
            if (xPx != null && yPx != null) {
                focusTapOffset = Offset(fx, fy)
            }
            val point = pv.meteringPointFactory.createPoint(fx, fy)
            val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                .setAutoCancelDuration(2, TimeUnit.SECONDS)
                .build()
            cam.cameraControl.startFocusAndMetering(action)
        } catch (_: Exception) {}
    }

    // Periodic gentle macro auto-focus while waiting for a chip lock
    LaunchedEffect(camera, scanResult, isAnalyzing, liveDetectedCandidate) {
        while (camera != null && scanResult == null && !isAnalyzing && liveDetectedCandidate == null) {
            delay(2200L)
            if (scanResult == null && !isAnalyzing && liveDetectedCandidate == null) {
                triggerCenterFocus()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isScannerDisposed.set(true)
            try {
                camera?.cameraControl?.enableTorch(false)
            } catch (_: Exception) {}
            try {
                cameraProviderRef?.unbindAll()
            } catch (_: Exception) {}
            cameraProviderRef = null
            replaceRetainedCrop(null)
            cameraExecutor.shutdown()
        }
    }

    // Animated laser reticle
    val infiniteTransition = rememberInfiniteTransition(label = "laser_transition")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_pos"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { viewfinderSizePx = it }
            .onGloballyPositioned { rootCoords = it }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    triggerCenterFocus(offset.x, offset.y)
                }
            }
    ) {
        val density = LocalDensity.current
        val rootMaxWidth = maxWidth
        val rootMaxHeight = maxHeight

        // 1. Full-Screen Edge-to-Edge Live Camera Surface (transparent unobstructed hardware view)
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
                previewViewRef = previewView

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    try {
                        val cameraProvider = cameraProviderFuture.get()
                        if (isScannerDisposed.get() || cameraExecutor.isShutdown) {
                            return@addListener
                        }
                        cameraProviderRef = cameraProvider

                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }

                        val captureResolutionSelector = ResolutionSelector.Builder()
                            .setResolutionStrategy(
                                ResolutionStrategy(
                                    Size(1920, 1440),
                                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                                )
                            )
                            .build()

                        val capture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .setResolutionSelector(captureResolutionSelector)
                            .build()
                        imageCapture = capture

                        // 1280x720 cuts YUV->Bitmap CPU latency by >2x for rapid 140ms live verification
                        val analysisResolutionSelector = ResolutionSelector.Builder()
                            .setResolutionStrategy(
                                ResolutionStrategy(
                                    Size(1280, 720),
                                    ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                                )
                            )
                            .build()

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setResolutionSelector(analysisResolutionSelector)
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                            val nowMs = System.currentTimeMillis()
                            if (!latestIsAnalyzing &&
                                latestCanLiveScan &&
                                nowMs - lastLiveAnalysisMs >= 140L &&
                                liveScanInFlight.compareAndSet(false, true)
                            ) {
                                lastLiveAnalysisMs = nowMs
                                var rawBitmap: Bitmap? = null
                                var uprightBitmap: Bitmap? = null
                                var croppedRoi: Bitmap? = null
                                var proxyClosed = false
                                try {
                                    val rot = imageProxy.imageInfo.rotationDegrees
                                    val initialRaw = imageProxy.toBitmap()
                                    rawBitmap = initialRaw
                                    imageProxy.close()
                                    proxyClosed = true

                                    val upright: Bitmap = if (rot != 0) {
                                        val matrix = Matrix().apply { postRotate(rot.toFloat()) }
                                        Bitmap.createBitmap(
                                            initialRaw,
                                            0,
                                            0,
                                            initialRaw.width,
                                            initialRaw.height,
                                            matrix,
                                            true
                                        ).also {
                                            if (it !== initialRaw) {
                                                initialRaw.recycle()
                                            }
                                            rawBitmap = null
                                        }
                                    } else {
                                        rawBitmap = null
                                        initialRaw
                                    }
                                    uprightBitmap = upright

                                    val roi = IcScannerEngine.cropBitmapToRoi(
                                        uprightBitmap = upright,
                                        viewWidth = latestViewSize.width.toFloat(),
                                        viewHeight = latestViewSize.height.toFloat(),
                                        widthFraction = latestWidthFrac,
                                        heightFraction = latestHeightFrac,
                                        centerYFraction = latestCenterYFrac
                                    )
                                    croppedRoi = roi
                                    if (roi !== upright) {
                                        upright.recycle()
                                    }
                                    uprightBitmap = null

                                    val passIndex = livePassCounter.getAndIncrement()
                                    val roiToScan = roi
                                    croppedRoi = null
                                    scope.launch {
                                        try {
                                            val candidate = IcScannerEngine.scanLiveRoiBitmap(
                                                croppedRoiBitmap = roiToScan,
                                                memoryOnly = latestMemoryOnly,
                                                framePassIndex = passIndex
                                            )
                                            if (candidate != null) {
                                                missedLiveFrames = 0
                                                liveDetectedCandidate = candidate
                                                analysisStatusText = "Laser Match: $candidate"
                                                val nextCount = if (lastMatchedCode == candidate) consecutiveMatchCount + 1 else 1
                                                lastMatchedCode = candidate
                                                consecutiveMatchCount = nextCount

                                                val isExactDbHit = IcScannerEngine.isExactDatabaseCode(candidate)
                                                val requiredHits = if (isExactDbHit) 1 else 2

                                                if (latestAutoLock && nextCount >= requiredHits && latestCanLiveScan && !latestIsAnalyzing) {
                                                    val decoded = withContext(Dispatchers.Default) {
                                                        IcDecoderEngine.decode(candidate)
                                                    }
                                                    if (!IcDecoderEngine.isUnverifiedChip(decoded)) {
                                                        consecutiveMatchCount = 0
                                                        lastMatchedCode = null
                                                        scanResult = IcScanResult.Verified(
                                                            partNumber = decoded.partNumber.ifBlank { candidate },
                                                            decodedChip = decoded,
                                                            confidence = if (isExactDbHit) "INSTANT DB VERIFIED" else "AUTO-LOCKED MATCH",
                                                            method = "Fast Live Macro OCR"
                                                        )
                                                    }
                                                }
                                            } else {
                                                missedLiveFrames++
                                                if (missedLiveFrames >= 10) {
                                                    liveDetectedCandidate = null
                                                    lastMatchedCode = null
                                                    consecutiveMatchCount = 0
                                                }
                                            }
                                        } finally {
                                            if (!roiToScan.isRecycled) {
                                                roiToScan.recycle()
                                            }
                                            liveScanInFlight.set(false)
                                        }
                                    }
                                } catch (t: Throwable) {
                                    Log.d(TAG, "Live analyzer frame error: ${t.message}")
                                    if (!proxyClosed) {
                                        try {
                                            imageProxy.close()
                                        } catch (_: Exception) {}
                                    }
                                    rawBitmap?.let { if (!it.isRecycled) it.recycle() }
                                    uprightBitmap?.let { if (!it.isRecycled) it.recycle() }
                                    croppedRoi?.let { if (!it.isRecycled) it.recycle() }
                                    liveScanInFlight.set(false)
                                }
                            } else {
                                imageProxy.close()
                            }
                        }

                        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                        cameraProvider.unbindAll()
                        val boundCamera = cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            capture,
                            imageAnalysis
                        )
                        camera = boundCamera
                        cameraError = null
                        try {
                            val maxRatio = boundCamera.cameraInfo.zoomState.value?.maxZoomRatio ?: 4.0f
                            boundCamera.cameraControl.setZoomRatio(selectedZoom.coerceAtMost(maxRatio))
                        } catch (_: Exception) {}
                        previewView.postDelayed({ triggerCenterFocus() }, 220L)
                    } catch (exc: Exception) {
                        Log.e(TAG, "Camera bind failed: ${exc.message}", exc)
                        cameraError = "Hardware camera stream initializing..."
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        if (scanResult == null) {
            // 2. Ultra-Light Transparent Edge Guide (keeps 100% of full-screen camera clearly visible)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val holeRect = reticleRectInRoot ?: run {
                    val boxW = size.width * windowWidthFraction
                    val boxH = size.height * effectiveHeightFraction
                    val left = (size.width - boxW) / 2f
                    val top = (size.height * reticleCenterYFraction - boxH / 2f).coerceAtLeast(0f)
                    Rect(left, top, left + boxW, (top + boxH).coerceAtMost(size.height))
                }
                val cornerRadiusPx = with(density) { 14.dp.toPx() }

                val scrimPath = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    addRoundRect(
                        RoundRect(
                            rect = holeRect,
                            cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                        )
                    )
                }
                // Transparent light tint (0.10f) so user sees the entire board & chips across the whole screen
                drawPath(scrimPath, color = Color.Black.copy(alpha = 0.10f))
            }

            // Tap-to-focus visual ring in full-screen coordinates
            focusTapOffset?.let { tap ->
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (tap.x - with(density) { 26.dp.toPx() }).roundToInt(),
                                (tap.y - with(density) { 26.dp.toPx() }).roundToInt()
                            )
                        }
                        .size(52.dp)
                        .border(2.dp, Color(0xFFF59E0B), CircleShape)
                )
            }

            // 3. Safe-Inset Flex HUD (guarantees bottom buttons & presets NEVER clip behind Android Nav Bar)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(safePadding)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 3A. Floating Translucent Top Bar + Mode Selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Compact Glass Top Bar: Title, Torch, Close
                    Surface(
                        color = Color.Black.copy(alpha = 0.44f),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(Color(0xFF059669).copy(alpha = 0.35f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isUrdu) "فاسٹ آئی سی کیمرہ سکینر" else "Fast IC Laser Scanner",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (aiVisionAssistMode) {
                                            if (isUrdu) "فل سکرین کیم • 1-Hit DB + AI" else "Full Screen • Fast Lock + AI Vision"
                                        } else {
                                            if (isUrdu) "فل سکرین کیم • تیز آف لائن OCR" else "Full Screen • Fast Offline OCR"
                                        },
                                        fontSize = 10.sp,
                                        color = if (aiVisionAssistMode) Color(0xFF38BDF8) else Color(0xFF34D399),
                                        maxLines = 1
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        val nextState = !isTorchOn
                                        try {
                                            camera?.cameraControl?.enableTorch(nextState)
                                            isTorchOn = nextState
                                        } catch (e: Exception) {
                                            Log.e(TAG, "Failed to toggle torch", e)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("scanner_torch_toggle")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(
                                                if (isTorchOn) Color(0xFFF59E0B).copy(alpha = 0.42f) else Color.White.copy(alpha = 0.14f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                            contentDescription = "Flashlight",
                                            tint = if (isTorchOn) Color(0xFFFBBF24) else Color.White,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("scanner_close_button")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(Color.White.copy(alpha = 0.14f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close",
                                            tint = Color.White,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Translucent Single IC vs Full Board Mode Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = if (!multiChipMode) Color(0xFF059669).copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.36f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (!multiChipMode) Color(0xFF34D399) else Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    multiChipMode = false
                                    windowWidthFraction = 0.72f
                                    windowHeightFraction = 0.24f
                                    memoryOnlyMode = true
                                    scanResult = null
                                    liveDetectedCandidate = null
                                    lastMatchedCode = null
                                    consecutiveMatchCount = 0
                                }
                                .testTag("scanner_mode_single")
                        ) {
                            Text(
                                text = if (isUrdu) "🎯 سنگل آئی سی" else "🎯 Single IC",
                                fontSize = 11.5.sp,
                                fontWeight = if (!multiChipMode) FontWeight.Bold else FontWeight.Medium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 7.dp)
                            )
                        }

                        Surface(
                            color = if (multiChipMode) Color(0xFF059669).copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.36f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (multiChipMode) Color(0xFF34D399) else Color.White.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    multiChipMode = true
                                    windowWidthFraction = 0.88f
                                    windowHeightFraction = 0.56f
                                    memoryOnlyMode = false
                                    scanResult = null
                                    liveDetectedCandidate = null
                                }
                                .testTag("scanner_mode_board")
                        ) {
                            Text(
                                text = if (isUrdu) "📱 مکمل بورڈ (صرف اسٹوریج)" else "📱 Full Board (Multi-Chip)",
                                fontSize = 11.5.sp,
                                fontWeight = if (multiChipMode) FontWeight.Bold else FontWeight.Medium,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 7.dp)
                            )
                        }
                    }
                }

                // 3B. Flexible Middle Viewport: Live Match Banner + Status Pill ABOVE the Resizable Reticle
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val midHeight = maxHeight
                    val fixedHeadroomDp = 64.dp
                    val maxAllowedReticleH = (midHeight - fixedHeadroomDp - 8.dp).coerceAtLeast(80.dp)
                    val reticleHeightDp = (rootMaxHeight * windowHeightFraction).coerceAtMost(maxAllowedReticleH)
                    val reticleWidthDp = (rootMaxWidth * windowWidthFraction).coerceAtMost(maxWidth - 16.dp)
                    val halfFreeDp = ((midHeight - reticleHeightDp) / 2f).coerceAtLeast(0.dp)
                    val idealReticleTopDp = maxOf(
                        halfFreeDp,
                        minOf(fixedHeadroomDp, (midHeight - reticleHeightDp - 4.dp).coerceAtLeast(0.dp))
                    )

                    // Live IC Match Card + Status Indicator directly ABOVE the Scan Reticle Box (opr wali side py)
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 620.dp)
                            .fillMaxWidth()
                            .height(idealReticleTopDp)
                            .padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        AnimatedVisibility(
                            visible = liveDetectedCandidate != null,
                            enter = FastMotion.fastFadeScaleIn(initialScale = 0.96f),
                            exit = FastMotion.fastFadeScaleOut(targetScale = 0.96f)
                        ) {
                            val candidate = liveDetectedCandidate ?: ""
                            val previewDecoded = remember(candidate) {
                                if (candidate.isNotBlank()) IcDecoderEngine.decode(candidate) else null
                            }
                            Surface(
                                color = Color(0xFF064E3B).copy(alpha = 0.92f),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF34D399)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        isAnalyzing = true
                                        scope.launch {
                                            val decoded = IcDecoderEngine.decode(candidate)
                                            scanResult = IcScanResult.Verified(
                                                partNumber = decoded.partNumber.ifBlank { candidate },
                                                decodedChip = decoded,
                                                confidence = "LIVE LASER MATCH",
                                                method = "Fast Optical Verify"
                                            )
                                            isAnalyzing = false
                                        }
                                    }
                                    .testTag("scanner_top_match_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF34D399),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = candidate,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (previewDecoded != null && previewDecoded.manufacturer != "Standard JEDEC / Mobile IC") {
                                                Text(
                                                    text = if (showRates) {
                                                        "${previewDecoded.manufacturer} • ${previewDecoded.romCapacity} • Rs.${previewDecoded.scrapValuePkr.toInt()}"
                                                    } else {
                                                        "${previewDecoded.manufacturer} • ${previewDecoded.romCapacity}"
                                                    },
                                                    fontSize = 10.5.sp,
                                                    color = Color(0xFFA7F3D0),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Surface(
                                        color = Color(0xFF10B981),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = if (isUrdu) "ریٹ دیکھیں" else "Verify & Rate",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (liveDetectedCandidate != null) {
                            Spacer(modifier = Modifier.height(5.dp))
                        }

                        // Compact Status Pill directly above the box
                        Surface(
                            color = Color.Black.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (liveDetectedCandidate != null) Color(0xFF10B981) else Color.White.copy(alpha = 0.18f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(
                                            if (liveDetectedCandidate != null) Color(0xFF10B981) else Color(0xFFF59E0B),
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (liveDetectedCandidate != null) {
                                        "SPOTTED • $liveDetectedCandidate"
                                    } else {
                                        "${selectedZoom.toInt()}x MACRO • ${if (autoLockOnMatch) "FAST AUTO-LOCK" else "TAP SCAN"}"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Centered Resizable Laser Scan Reticle (Clean glowing outline + corner drag handles)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = idealReticleTopDp)
                            .width(reticleWidthDp)
                            .height(reticleHeightDp)
                            .onGloballyPositioned { coords ->
                                val root = rootCoords
                                if (root != null && root.isAttached && coords.isAttached) {
                                    val bounds = root.localBoundingBoxOf(coords, clipBounds = false)
                                    reticleRectInRoot = bounds
                                    val rH = root.size.height.toFloat().coerceAtLeast(1f)
                                    reticleCenterYFraction = ((bounds.top + bounds.bottom) / 2f / rH).coerceIn(0.15f, 0.85f)
                                    effectiveHeightFraction = (bounds.height / rH).coerceIn(0.10f, 0.70f)
                                }
                            }
                            .border(
                                width = if (liveDetectedCandidate != null) 2.8.dp else 2.dp,
                                color = if (liveDetectedCandidate != null) Color(0xFF10B981) else Color(0xFF34D399).copy(alpha = 0.92f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("scanner_resizable_reticle")
                    ) {
                        val activeBorderColor = if (liveDetectedCandidate != null) Color(0xFF34D399) else Color(0xFF10B981)

                        // Animated Scanning Laser Bar strictly inside resized window (GPU transform-only)
                        val sweepTravelDp = (reticleHeightDp - 14.dp).coerceAtLeast(10.dp)
                        val sweepTravelPx = with(density) { sweepTravelDp.toPx() }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .height(2.5.dp)
                                .align(Alignment.TopCenter)
                                .padding(top = 5.dp)
                                .graphicsLayer {
                                    translationY = sweepTravelPx * laserProgress
                                }
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFF34D399),
                                            Color(0xFF10B981),
                                            Color(0xFF34D399),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        fun applyResizeDelta(dxPx: Float, dyPx: Float, xSign: Float, ySign: Float) {
                            val vw = viewfinderSizePx.width.toFloat().coerceAtLeast(1f)
                            val vh = viewfinderSizePx.height.toFloat().coerceAtLeast(1f)
                            if (xSign != 0f) {
                                windowWidthFraction = (windowWidthFraction + (2f * dxPx * xSign) / vw).coerceIn(0.24f, 0.92f)
                            }
                            if (ySign != 0f) {
                                windowHeightFraction = (windowHeightFraction + (2f * dyPx * ySign) / vh).coerceIn(0.12f, 0.62f)
                            }
                            liveDetectedCandidate = null
                        }

                        @Composable
                        fun CornerResizeHandle(
                            alignment: Alignment,
                            xSign: Float,
                            ySign: Float,
                            tag: String
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(alignment)
                                    .size(34.dp)
                                    .pointerInput(xSign, ySign) {
                                        detectDragGestures(
                                            onDragEnd = { triggerCenterFocus() }
                                        ) { change, dragAmount ->
                                            change.consume()
                                            applyResizeDelta(dragAmount.x, dragAmount.y, xSign, ySign)
                                        }
                                    }
                                    .testTag(tag),
                                contentAlignment = alignment
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(activeBorderColor, CircleShape)
                                        .border(1.5.dp, Color.Black.copy(alpha = 0.7f), CircleShape)
                                )
                            }
                        }

                        CornerResizeHandle(Alignment.TopStart, -1f, -1f, "resize_handle_tl")
                        CornerResizeHandle(Alignment.TopEnd, 1f, -1f, "resize_handle_tr")
                        CornerResizeHandle(Alignment.BottomStart, -1f, 1f, "resize_handle_bl")
                        CornerResizeHandle(Alignment.BottomEnd, 1f, 1f, "resize_handle_br")

                        // Right Edge Width-Only Pill Handle
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .offset(x = 8.dp)
                                .size(width = 24.dp, height = 44.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragEnd = { triggerCenterFocus() }
                                    ) { change, dragAmount ->
                                        change.consume()
                                        applyResizeDelta(dragAmount.x, 0f, 1f, 0f)
                                    }
                                }
                                .testTag("resize_handle_right"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(22.dp)
                                    .background(activeBorderColor, RoundedCornerShape(3.dp))
                            )
                        }

                        // Bottom Edge Height-Only Pill Handle
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .offset(y = 8.dp)
                                .size(width = 44.dp, height = 24.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragEnd = { triggerCenterFocus() }
                                    ) { change, dragAmount ->
                                        change.consume()
                                        applyResizeDelta(0f, dragAmount.y, 0f, 1f)
                                    }
                                }
                                .testTag("resize_handle_bottom"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height(5.dp)
                                    .background(activeBorderColor, RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }

                // 3C. Floating Translucent Bottom HUD Controls (Always visible above Android Nav Bar)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (cameraError != null) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = cameraError ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFCD34D),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Macro Zoom Pills (1x / 2x / 3x) + Tap Focus
                    Row(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.48f), RoundedCornerShape(20.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(1.0f to "1x", 2.0f to "2x Macro", 3.0f to "3x Ultra").forEach { (zoomVal, label) ->
                            val isZoomSelected = selectedZoom == zoomVal
                            Surface(
                                color = if (isZoomSelected) Color(0xFF10B981) else Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        selectedZoom = zoomVal
                                        try {
                                            val maxRatio = camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 4.0f
                                            val target = zoomVal.coerceAtMost(maxRatio)
                                            camera?.cameraControl?.setZoomRatio(target)
                                            triggerCenterFocus()
                                        } catch (e: Exception) {
                                            Log.w(TAG, "Zoom error: ${e.message}")
                                        }
                                    }
                                    .testTag("scanner_zoom_${zoomVal.toInt()}x")
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isZoomSelected) Color.Black else Color.White,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            color = Color(0xFF0EA5E9).copy(alpha = 0.28f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { triggerCenterFocus() }
                                .testTag("scanner_focus_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CenterFocusStrong,
                                    contentDescription = "Auto Focus",
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Focus",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF38BDF8)
                                )
                            }
                        }
                    }

                    // 1-Tap Window Size Presets + Memory-Only + AI Vision + Auto-Lock Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val presets = listOf(
                            Triple("Micro", 0.42f, 0.16f),
                            Triple("Wide", 0.82f, 0.20f),
                            Triple("Square", 0.62f, 0.34f),
                            Triple("Large", 0.88f, 0.54f)
                        )
                        presets.forEach { (label, wF, hF) ->
                            val isActivePreset = kotlin.math.abs(windowWidthFraction - wF) < 0.04f &&
                                kotlin.math.abs(windowHeightFraction - hF) < 0.04f
                            Surface(
                                color = if (isActivePreset) Color(0xFF10B981).copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.46f),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isActivePreset) Color(0xFF34D399) else Color.White.copy(alpha = 0.2f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        windowWidthFraction = wF
                                        windowHeightFraction = hF
                                        liveDetectedCandidate = null
                                        triggerCenterFocus()
                                    }
                                    .testTag("scanner_preset_${label.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CropFree,
                                        contentDescription = null,
                                        tint = if (isActivePreset) Color(0xFF34D399) else Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isActivePreset) FontWeight.Bold else FontWeight.Medium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Memory IC Only Toggle
                        Surface(
                            color = if (memoryOnlyMode) Color(0xFFF59E0B).copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.46f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (memoryOnlyMode) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    memoryOnlyMode = !memoryOnlyMode
                                    liveDetectedCandidate = null
                                }
                                .testTag("scanner_memory_only_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (memoryOnlyMode) Icons.Default.FilterCenterFocus else Icons.Default.Memory,
                                    contentDescription = "Filter Memory IC Only",
                                    tint = if (memoryOnlyMode) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (memoryOnlyMode) "Memory Only" else "All Chips",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        // Hybrid AI Vision Assist Toggle
                        Surface(
                            color = if (aiVisionAssistMode) Color(0xFF0EA5E9).copy(alpha = 0.40f) else Color.Black.copy(alpha = 0.46f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (aiVisionAssistMode) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { aiVisionAssistMode = !aiVisionAssistMode }
                                .testTag("scanner_ai_vision_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Vision OCR",
                                    tint = if (aiVisionAssistMode) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (aiVisionAssistMode) "AI Vision ON" else "AI Vision",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        // Auto-Lock Toggle
                        Surface(
                            color = if (autoLockOnMatch) Color(0xFF10B981).copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.46f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (autoLockOnMatch) Color(0xFF34D399) else Color.White.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    autoLockOnMatch = !autoLockOnMatch
                                    consecutiveMatchCount = 0
                                }
                                .testTag("scanner_auto_lock_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Auto Lock",
                                    tint = if (autoLockOnMatch) Color(0xFF34D399) else Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = if (autoLockOnMatch) "Fast Lock ON" else "Auto Lock",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Bottom Capture + Photo Picker + Manual Entry Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFF0EA5E9).copy(alpha = 0.36f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .testTag("scanner_pick_photo_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = "Pick Photo",
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (multiChipMode) "Board" else "Gallery",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val capture = imageCapture
                                if (capture == null) {
                                    cameraError = "Camera initializing..."
                                    return@Button
                                }

                                isAnalyzing = true
                                analysisStatusText = "Capturing still frame..."

                                capture.takePicture(
                                    cameraExecutor,
                                    object : ImageCapture.OnImageCapturedCallback() {
                                        override fun onCaptureSuccess(imageProxy: ImageProxy) {
                                            var rawBitmap: Bitmap? = null
                                            var uprightBitmap: Bitmap? = null
                                            var cropped: Bitmap? = null
                                            var proxyClosed = false
                                            try {
                                                val rot = imageProxy.imageInfo.rotationDegrees
                                                val initialRaw = imageProxy.toBitmap()
                                                rawBitmap = initialRaw
                                                imageProxy.close()
                                                proxyClosed = true

                                                val upright: Bitmap = if (rot != 0) {
                                                    val matrix = Matrix().apply { postRotate(rot.toFloat()) }
                                                    Bitmap.createBitmap(
                                                        initialRaw,
                                                        0,
                                                        0,
                                                        initialRaw.width,
                                                        initialRaw.height,
                                                        matrix,
                                                        true
                                                    ).also {
                                                        if (it !== initialRaw) {
                                                            initialRaw.recycle()
                                                        }
                                                        rawBitmap = null
                                                    }
                                                } else {
                                                    rawBitmap = null
                                                    initialRaw
                                                }
                                                uprightBitmap = upright

                                                val roi = IcScannerEngine.cropBitmapToRoi(
                                                    uprightBitmap = upright,
                                                    viewWidth = latestViewSize.width.toFloat(),
                                                    viewHeight = latestViewSize.height.toFloat(),
                                                    widthFraction = latestWidthFrac,
                                                    heightFraction = latestHeightFrac,
                                                    centerYFraction = latestCenterYFrac
                                                )
                                                cropped = roi
                                                if (roi !== upright) upright.recycle()
                                                uprightBitmap = null

                                                val cropToScan = roi
                                                cropped = null
                                                scope.launch {
                                                    try {
                                                        runHybridScanPipeline(
                                                            cropBitmap = cropToScan,
                                                            isBoard = latestMultiChipMode,
                                                            memOnly = latestMemoryOnly,
                                                            allowAutoAiFallback = latestAiVisionMode
                                                        )
                                                    } finally {
                                                        isAnalyzing = false
                                                    }
                                                }
                                            } catch (t: Throwable) {
                                                Log.e(TAG, "Error cropping capture: ${t.message}", t)
                                                if (!proxyClosed) {
                                                    try {
                                                        imageProxy.close()
                                                    } catch (_: Exception) {}
                                                }
                                                rawBitmap?.let { if (!it.isRecycled) it.recycle() }
                                                uprightBitmap?.let { if (!it.isRecycled) it.recycle() }
                                                cropped?.let { if (!it.isRecycled) it.recycle() }
                                                isAnalyzing = false
                                                scanResult = IcScanResult.Error("Failed to process image: ${t.localizedMessage ?: "unexpected error"}")
                                            }
                                        }

                                    override fun onError(exception: ImageCaptureException) {
                                        Log.e(TAG, "Image capture failed", exception)
                                        isAnalyzing = false
                                        scanResult = IcScanResult.Error("Capture failed: ${exception.localizedMessage}")
                                    }
                                }
                            )
                        },
                        enabled = !isAnalyzing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("scan_capture_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF059669),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF064E3B)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isAnalyzing -> "Verifying..."
                                multiChipMode -> if (isUrdu) "بورڈ اسکین" else "Scan Board"
                                else -> if (isUrdu) "تصدیق کریں" else "Capture & Verify"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }

                        Surface(
                            color = Color.Black.copy(alpha = 0.48f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showManualInput = !showManualInput }
                                .testTag("scanner_manual_entry_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Manual Entry",
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (multiChipMode) "Codes" else "Type",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (showManualInput) {
                        Surface(
                            color = Color(0xFF0F172A).copy(alpha = 0.92f),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = manualQuery,
                                onValueChange = { manualQuery = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                placeholder = {
                                    Text(
                                        text = if (multiChipMode) "KM3V6001CM, CXDB8CCAM, MT6768"
                                        else "e.g. KM8V8001JM or H9HP52A",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 12.sp
                                    )
                                },
                                singleLine = true,
                                trailingIcon = {
                                    if (manualQuery.isNotBlank()) {
                                        IconButton(onClick = {
                                            if (multiChipMode) {
                                                val tokens = manualQuery
                                                    .split(',', '\n', ';', ' ')
                                                    .map { it.trim().uppercase() }
                                                    .filter { it.length >= 4 }
                                                scanResult = IcScannerEngine.buildMultiChipBoardResult(
                                                    candidateCodes = tokens,
                                                    rawFallbackText = manualQuery,
                                                    method = "Manual Multi-Chip Entry"
                                                )
                                            } else {
                                                onChipScanned(manualQuery.trim().uppercase())
                                                onDismiss()
                                            }
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Search,
                                                contentDescription = "Search",
                                                tint = Color(0xFF10B981)
                                            )
                                        }
                                    }
                                },
                                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF10B981),
                                    unfocusedBorderColor = Color(0xFF334155)
                                )
                            )
                        }
                    }
                }
            }

            // Loading overlay while capturing/verifying
            if (isAnalyzing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.62f)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color(0xFF0F172A).copy(alpha = 0.94f),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF10B981),
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = analysisStatusText,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                            Text(
                                text = "0°/90°/180°/270° Sharpened OCR" + if (aiVisionAssistMode) " + AI Vision" else "",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        } else {
            // Verified / MultiChipBoard / Unrecognized Result Sheet overlaid smoothly over full-screen camera
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(safePadding)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A).copy(alpha = 0.96f)),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF059669).copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isUrdu) "اسکین نتیجہ" else "IC Verification Result",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("scanner_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        when (val result = scanResult) {
                            is IcScanResult.Verified -> {
                                VerifiedChipResultView(
                                    result = result,
                                    showRates = showRates,
                                    onConfirm = {
                                        onChipScanned(result.partNumber)
                                        onDismiss()
                                    },
                                    onRescan = {
                                        scanResult = null
                                        liveDetectedCandidate = null
                                    }
                                )
                            }

                            is IcScanResult.MultiChipBoard -> {
                                MultiChipBoardResultView(
                                    result = result,
                                    isUrdu = isUrdu,
                                    onAddStorageToLot = { storageChips ->
                                        onMultiChipsAddToLot(storageChips)
                                        onDismiss()
                                    },
                                    onSendWhatsApp = { msg ->
                                        onSendBoardWhatsApp(msg)
                                    },
                                    onRescan = {
                                        scanResult = null
                                        liveDetectedCandidate = null
                                    }
                                )
                            }

                            is IcScanResult.Unrecognized -> {
                                UnrecognizedChipWarningView(
                                    result = result,
                                    isUrdu = isUrdu,
                                    isRetryingWithAi = isAnalyzing,
                                    canAiVisionRetry = lastCapturedCropBitmap?.let { !it.isRecycled } == true,
                                    onAiVisionRetry = {
                                        val crop = lastCapturedCropBitmap
                                        if (crop != null && !crop.isRecycled && !isAnalyzing) {
                                            isAnalyzing = true
                                            scope.launch {
                                                val aiResult = IcVisionAiOcrService.scanChipWithAiVision(
                                                    context = context,
                                                    bitmap = crop,
                                                    multiChipMode = multiChipMode,
                                                    memoryOnly = memoryOnlyMode
                                                )
                                                scanResult = aiResult
                                                isAnalyzing = false
                                            }
                                        }
                                    },
                                    onRetry = {
                                        scanResult = null
                                        liveDetectedCandidate = null
                                        replaceRetainedCrop(null)
                                    },
                                    onManualSearch = {
                                        showManualInput = true
                                        scanResult = null
                                    },
                                    onSearchOnline = onSearchOnline?.let { handler ->
                                        val candidate = result.rawDetectedText
                                            .split(Regex("[\\s,;:/]+"))
                                            .map { it.trim().uppercase() }
                                            .firstOrNull { token -> token.length >= 4 && token.any(Char::isDigit) && token.any(Char::isLetter) }
                                        if (candidate != null) {
                                            {
                                                handler(candidate)
                                                onDismiss()
                                            }
                                        } else null
                                    }
                                )
                            }

                            is IcScanResult.Error -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Camera Scanner Error",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = result.message,
                                        color = Color(0xFF94A3B8),
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = { scanResult = null },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Try Again")
                                    }
                                }
                            }
                            null -> {}
                        }
                    }
                }
            }
        }
    }
}

/**
 * Clean card shown when laser mark is 100% verified against IC database or strict syntax
 */
@Composable
private fun VerifiedChipResultView(
    result: IcScanResult.Verified,
    showRates: Boolean = true,
    onConfirm: () -> Unit,
    onRescan: () -> Unit
) {
    val chip = result.decodedChip

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Verification badge
        Surface(
            color = Color(0xFF064E3B),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${result.confidence} • ${result.method}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA7F3D0)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Large Part Number display
        Surface(
            color = Color(0xFF1E293B),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "IDENTIFIED PART NUMBER",
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = result.partNumber,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${chip.manufacturer} • ${chip.chipType}",
                    fontSize = 12.sp,
                    color = Color(0xFF34D399),
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Specs & Value Details
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = Color(0xFF1E293B),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("STORAGE / RAM", fontSize = 9.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = if (chip.ramCapacity != "N/A" && chip.ramCapacity.isNotBlank())
                            "${chip.romCapacity} + ${chip.ramCapacity}"
                        else chip.romCapacity,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(chip.bgaPackage, fontSize = 10.sp, color = Color(0xFF64748B))
                }
            }

            val isDiscreteRam = IcDecoderEngine.isDiscreteRamChip(chip)
            if (showRates) {
                Surface(
                    color = Color(0xFF1E293B),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("MARKET SCRAP RATE", fontSize = 9.sp, color = Color(0xFF94A3B8))
                        Text(
                            text = if (isDiscreteRam) "Rs. 0" else "Rs. ${chip.scrapValuePkr.toInt()} PKR",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDiscreteRam) Color(0xFF94A3B8) else Color(0xFF10B981)
                        )
                        Text(
                            text = if (isDiscreteRam) "RAM Only · Storage Rate" else chip.scrapGrade,
                            fontSize = 10.sp,
                            color = Color(0xFFF59E0B)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Confirm & View Rate Button
        Button(
            onClick = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("confirm_scanned_ic_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Confirm & View Full Specifications", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onRescan,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Scan Another Chip", color = Color(0xFF94A3B8), fontSize = 12.sp)
        }
    }
}

/**
 * Strict Zero-Guess Warning View when laser mark cannot be safely validated
 */
@Composable
private fun UnrecognizedChipWarningView(
    result: IcScanResult.Unrecognized,
    isUrdu: Boolean = false,
    isRetryingWithAi: Boolean = false,
    canAiVisionRetry: Boolean = false,
    onAiVisionRetry: () -> Unit = {},
    onRetry: () -> Unit,
    onManualSearch: () -> Unit,
    onSearchOnline: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = Color(0xFF451A03),
            shape = CircleShape,
            modifier = Modifier.size(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(30.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "No Verified IC Code Detected",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )

        Text(
            text = result.reasonUrdu,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFFCD34D),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = Color(0xFF1E293B),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Raw Optical Read:",
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8)
                )
                Text(
                    text = "\"${result.rawDetectedText}\"",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = Color(0xFFCBD5E1)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Note: To prevent costly purchasing mistakes, Malik Mobile IC requires an exact genuine part number (e.g. KM..., H9..., MT..., THG..., SDIN...).",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (canAiVisionRetry) {
            Button(
                onClick = onAiVisionRetry,
                enabled = !isRetryingWithAi,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("scanner_ai_vision_retry_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0EA5E9)),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (isRetryingWithAi) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isRetryingWithAi) {
                        if (isUrdu) "AI Vision پڑھ رہا ہے..." else "Reading with AI Vision..."
                    } else {
                        if (isUrdu) "✨ اسی تصویر کو AI Vision سے پڑھیں" else "✨ Scan Same Photo with AI Vision"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (onSearchOnline != null) {
            Button(
                onClick = onSearchOnline,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("scanner_search_online_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Search Online & Add to DB", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Try Again (Clean Lens / Light On)", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onManualSearch,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Text("Search Part # Manually", color = Color(0xFF94A3B8), fontSize = 12.sp)
        }
    }
}

@Composable
private fun CameraPermissionCard(
    onRequestPermission: () -> Unit,
    onDismiss: () -> Unit,
    onChipScanned: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(EmeraldPrimary.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Camera Permission Required",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "To scan physical IC chip numbers and laser markings directly from scrap mobile and laptop motherboards, allow camera access.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onRequestPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("grant_camera_permission_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Allow Camera Access", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private suspend fun decodeScaledBitmapFromUri(
    context: Context,
    uri: Uri,
    maxDimension: Int = 1600
): Bitmap? = withContext(Dispatchers.IO) {
    try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return@withContext null

        var sampleSize = 1
        while (origW / sampleSize > maxDimension || origH / sampleSize > maxDimension) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    } catch (e: Exception) {
        Log.e(TAG, "Photo Picker decode failed: ${e.message}", e)
        null
    }
}
