package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FastMotion
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.DecodedIcChip
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.IcScanResult
import com.example.data.repository.IcScannerEngine
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

private const val TAG = "CameraChipScanner"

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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                CameraViewfinderView(
                    isUrdu = isUrdu,
                    onDismiss = onDismiss,
                    onChipScanned = onChipScanned,
                    onMultiChipsAddToLot = onMultiChipsAddToLot,
                    onSendBoardWhatsApp = onSendBoardWhatsApp,
                    onSearchOnline = onSearchOnline
                )
            } else {
                CameraPermissionCard(
                    onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onDismiss = onDismiss,
                    onChipScanned = onChipScanned
                )
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraViewfinderView(
    isUrdu: Boolean,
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
    var selectedZoom by remember { mutableFloatStateOf(1.0f) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    // Single IC vs Full Board Multi-Chip Mode
    var multiChipMode by remember { mutableStateOf(false) }

    // Resizable Scanner Window (isolates target memory IC from neighboring CPU/PMIC chips)
    var windowWidthFraction by remember { mutableFloatStateOf(0.54f) }
    var windowHeightFraction by remember { mutableFloatStateOf(0.42f) }
    var memoryOnlyMode by remember { mutableStateOf(true) }
    var viewfinderSizePx by remember { mutableStateOf(IntSize.Zero) }

    // Live OCR detection state (updates continuously as user aims camera inside resized ROI)
    var liveDetectedCandidate by remember { mutableStateOf<String?>(null) }
    var missedLiveFrames by remember { mutableIntStateOf(0) }
    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisStatusText by remember { mutableStateOf("Target chip inside box") }

    // High-precision result after user captures or confirms live candidate
    var scanResult by remember { mutableStateOf<IcScanResult?>(null) }

    // Manual search mode in case chip is physically burned/corroded
    var showManualInput by remember { mutableStateOf(false) }
    var manualQuery by remember { mutableStateOf("") }

    // Latest reactive snapshots read safely by CameraX analyzer & capture callbacks
    val latestWidthFrac by rememberUpdatedState(windowWidthFraction)
    val latestHeightFrac by rememberUpdatedState(windowHeightFraction)
    val latestMemoryOnly by rememberUpdatedState(memoryOnlyMode)
    val latestMultiChipMode by rememberUpdatedState(multiChipMode)
    val latestViewSize by rememberUpdatedState(viewfinderSizePx)
    val latestIsAnalyzing by rememberUpdatedState(isAnalyzing)
    val latestCanLiveScan by rememberUpdatedState(scanResult == null && !multiChipMode)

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
                    val result = if (multiChipMode) {
                        IcScannerEngine.processMultiChipBoardImage(bmp)
                    } else {
                        IcScannerEngine.processCapturedChipImage(bmp, memoryOnly = memoryOnlyMode)
                    }
                    bmp.recycle()
                    scanResult = result
                } else {
                    scanResult = IcScanResult.Error("Could not read selected photo.")
                }
                isAnalyzing = false
            }
        }
    }

    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val textRecognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    fun triggerCenterFocus(xPx: Float? = null, yPx: Float? = null) {
        val pv = previewViewRef ?: return
        val cam = camera ?: return
        if (pv.width <= 0 || pv.height <= 0) return
        try {
            val fx = xPx ?: (pv.width / 2f)
            val fy = yPx ?: (pv.height / 2f)
            val point = pv.meteringPointFactory.createPoint(fx, fy)
            val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                .build()
            cam.cameraControl.startFocusAndMetering(action)
        } catch (_: Exception) {}
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                camera?.cameraControl?.enableTorch(false)
            } catch (_: Exception) {}
            cameraExecutor.shutdown()
        }
    }

    // Animated laser reticle
    val infiniteTransition = rememberInfiniteTransition(label = "laser_transition")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_pos"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF059669).copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header: Title & Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF059669).copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Precision IC Laser Scanner",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "100% Offline Precision OCR",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF34D399)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Flashlight toggle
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
                                .size(36.dp)
                                .background(
                                    if (isTorchOn) Color(0xFFF59E0B).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.1f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                contentDescription = "Flashlight",
                                tint = if (isTorchOn) Color(0xFFF59E0B) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    // Close button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("scanner_close_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Single IC vs Full Board (Multi-Chip Storage-Only) Mode Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = if (!multiChipMode) Color(0xFF10B981).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (!multiChipMode) Color(0xFF10B981) else Color(0xFF334155)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            multiChipMode = false
                            windowWidthFraction = 0.54f
                            windowHeightFraction = 0.42f
                            memoryOnlyMode = true
                            scanResult = null
                            liveDetectedCandidate = null
                        }
                        .testTag("scanner_mode_single")
                ) {
                    Text(
                        text = if (isUrdu) "🎯 سنگل آئی سی" else "🎯 Single IC",
                        fontSize = 11.5.sp,
                        fontWeight = if (!multiChipMode) FontWeight.Bold else FontWeight.Medium,
                        color = if (!multiChipMode) Color(0xFF34D399) else Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                Surface(
                    color = if (multiChipMode) Color(0xFF10B981).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (multiChipMode) Color(0xFF10B981) else Color(0xFF334155)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            multiChipMode = true
                            windowWidthFraction = 0.88f
                            windowHeightFraction = 0.80f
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
                        color = if (multiChipMode) Color(0xFF34D399) else Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Viewfinder or Result Display
            if (scanResult == null) {
                // Camera Viewfinder Box with Resizable HUD Reticle & Dimmed Surroundings
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .border(
                            1.5.dp,
                            if (liveDetectedCandidate != null) Color(0xFF10B981) else Color(0xFF334155),
                            RoundedCornerShape(16.dp)
                        )
                        .onSizeChanged { viewfinderSizePx = it }
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                triggerCenterFocus(offset.x, offset.y)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val density = LocalDensity.current
                    val reticleWidthDp = maxWidth * windowWidthFraction
                    val reticleHeightDp = maxHeight * windowHeightFraction

                    // Real CameraX Surface with ImageAnalysis & ImageCapture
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

                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }

                                    val capture = ImageCapture.Builder()
                                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                        .build()
                                    imageCapture = capture

                                    val imageAnalysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()

                                    imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null && !latestIsAnalyzing && latestCanLiveScan) {
                                            val rot = imageProxy.imageInfo.rotationDegrees
                                            val uprightW = if (rot == 90 || rot == 270) mediaImage.height else mediaImage.width
                                            val uprightH = if (rot == 90 || rot == 270) mediaImage.width else mediaImage.height
                                            val roiRect = IcScannerEngine.computeFillCenterRoiRect(
                                                imageWidth = uprightW,
                                                imageHeight = uprightH,
                                                viewWidth = latestViewSize.width.toFloat(),
                                                viewHeight = latestViewSize.height.toFloat(),
                                                widthFraction = latestWidthFrac,
                                                heightFraction = latestHeightFrac
                                            )
                                            val inputImage = InputImage.fromMediaImage(mediaImage, rot)
                                            textRecognizer.process(inputImage)
                                                .addOnSuccessListener { visionText ->
                                                    val candidate = IcScannerEngine.extractVerifiedCandidateFromVisionText(
                                                        visionText = visionText,
                                                        roiRect = roiRect,
                                                        memoryOnly = latestMemoryOnly
                                                    )
                                                    if (candidate != null) {
                                                        missedLiveFrames = 0
                                                        liveDetectedCandidate = candidate
                                                        analysisStatusText = "Laser Match: $candidate"
                                                    } else {
                                                        missedLiveFrames++
                                                        if (missedLiveFrames >= 8) {
                                                            liveDetectedCandidate = null
                                                        }
                                                    }
                                                }
                                                .addOnCompleteListener {
                                                    imageProxy.close()
                                                }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }

                                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                                    cameraProvider.unbindAll()
                                    camera = cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview,
                                        capture,
                                        imageAnalysis
                                    )
                                } catch (exc: Exception) {
                                    Log.e(TAG, "Camera bind failed: ${exc.message}", exc)
                                    cameraError = "Hardware camera stream initializing..."
                                }
                            }, ContextCompat.getMainExecutor(ctx))

                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Dimmed Scrim Outside the Resizable Scanner Box (masks neighboring chips visually)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val boxW = size.width * windowWidthFraction
                        val boxH = size.height * windowHeightFraction
                        val left = (size.width - boxW) / 2f
                        val top = (size.height - boxH) / 2f
                        val cornerRadiusPx = with(density) { 12.dp.toPx() }

                        val scrimPath = Path().apply {
                            fillType = PathFillType.EvenOdd
                            addRect(Rect(0f, 0f, size.width, size.height))
                            addRoundRect(
                                RoundRect(
                                    rect = Rect(left, top, left + boxW, top + boxH),
                                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                                )
                            )
                        }
                        drawPath(scrimPath, color = Color.Black.copy(alpha = 0.62f))
                    }

                    // Resizable Laser Scan Reticle with Corner & Edge Drag Handles
                    Box(
                        modifier = Modifier
                            .width(reticleWidthDp)
                            .height(reticleHeightDp)
                            .border(
                                width = if (liveDetectedCandidate != null) 2.5.dp else 1.8.dp,
                                color = if (liveDetectedCandidate != null) Color(0xFF10B981) else Color(0xFF34D399).copy(alpha = 0.85f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .testTag("scanner_resizable_reticle")
                    ) {
                        val activeBorderColor = if (liveDetectedCandidate != null) Color(0xFF34D399) else Color(0xFF10B981)

                        // Animated Scanning Laser Bar strictly inside resized window (GPU transform-only, zero relayout)
                        val sweepTravelDp = (reticleHeightDp - 16.dp).coerceAtLeast(12.dp)
                        val sweepTravelPx = with(density) { sweepTravelDp.toPx() }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .height(2.5.dp)
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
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

                        // Helper function for symmetrical drag delta updates
                        fun applyResizeDelta(dxPx: Float, dyPx: Float, xSign: Float, ySign: Float) {
                            val vw = viewfinderSizePx.width.toFloat().coerceAtLeast(1f)
                            val vh = viewfinderSizePx.height.toFloat().coerceAtLeast(1f)
                            if (xSign != 0f) {
                                windowWidthFraction = (windowWidthFraction + (2f * dxPx * xSign) / vw).coerceIn(0.22f, 0.90f)
                            }
                            if (ySign != 0f) {
                                windowHeightFraction = (windowHeightFraction + (2f * dyPx * ySign) / vh).coerceIn(0.18f, 0.86f)
                            }
                            liveDetectedCandidate = null
                        }

                        // 4 Corner Drag Handles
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

                    // Top Status + Resizable Dimensions Pill
                    Surface(
                        color = Color.Black.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 8.dp)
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
                                    "SPOTTED • ${(windowWidthFraction * 100).roundToInt()}×${(windowHeightFraction * 100).roundToInt()}%"
                                } else {
                                    "DRAG CORNERS • ${(windowWidthFraction * 100).roundToInt()}×${(windowHeightFraction * 100).roundToInt()}%"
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

                    // Macro Zoom Pills (1x / 2x / 3x) + Tap Focus at bottom of viewfinder
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                            .background(Color.Black.copy(alpha = 0.68f), RoundedCornerShape(20.dp))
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
                            color = Color(0xFF0EA5E9).copy(alpha = 0.25f),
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

                    // Loading overlay while capturing and verifying
                    if (isAnalyzing) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(
                                    color = Color(0xFF10B981),
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Multi-Pass Optical Laser Reader...",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Scanning strictly inside resized chip box",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    if (cameraError != null) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 44.dp)
                        ) {
                            Text(
                                text = cameraError ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFCD34D),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 1-Tap Window Size Presets + Memory-Only Filter Pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val presets = listOf(
                        Triple("Micro", 0.34f, 0.24f),
                        Triple("Wide", 0.72f, 0.28f),
                        Triple("Square", 0.54f, 0.46f),
                        Triple("Large", 0.84f, 0.76f)
                    )
                    presets.forEach { (label, wF, hF) ->
                        val isActivePreset = kotlin.math.abs(windowWidthFraction - wF) < 0.04f &&
                            kotlin.math.abs(windowHeightFraction - hF) < 0.04f
                        Surface(
                            color = if (isActivePreset) Color(0xFF10B981).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isActivePreset) Color(0xFF10B981) else Color(0xFF334155)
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
                                    tint = if (isActivePreset) Color(0xFF34D399) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isActivePreset) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isActivePreset) Color(0xFF34D399) else Color(0xFFCBD5E1)
                                )
                            }
                        }
                    }

                    // Memory IC Only Toggle (prevents nearby CPU / PMIC chips from matching)
                    Surface(
                        color = if (memoryOnlyMode) Color(0xFFF59E0B).copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (memoryOnlyMode) Color(0xFFF59E0B) else Color(0xFF334155)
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
                                tint = if (memoryOnlyMode) Color(0xFFFBBF24) else Color(0xFF94A3B8),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (memoryOnlyMode) "Memory Only" else "All Chips",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (memoryOnlyMode) Color(0xFFFBBF24) else Color(0xFFCBD5E1)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Live candidate quick confirmation banner
                AnimatedVisibility(
                    visible = liveDetectedCandidate != null,
                    enter = FastMotion.fastFadeScaleIn(initialScale = 0.96f),
                    exit = FastMotion.fastFadeScaleOut(targetScale = 0.96f)
                ) {
                    val candidate = liveDetectedCandidate ?: ""
                    Surface(
                        color = Color(0xFF064E3B),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // Trigger instant verification of live spotted candidate
                                isAnalyzing = true
                                scope.launch {
                                    val decoded = com.example.data.repository.IcDecoderEngine.decode(candidate)
                                    scanResult = IcScanResult.Verified(
                                        partNumber = candidate,
                                        decodedChip = decoded,
                                        confidence = "LIVE LASER MATCH",
                                        method = "Real-Time Optical OCR"
                                    )
                                    isAnalyzing = false
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF34D399),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Detected IC Part #:",
                                        fontSize = 10.sp,
                                        color = Color(0xFFA7F3D0)
                                    )
                                    Text(
                                        text = candidate,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }
                            }

                            Surface(
                                color = Color(0xFF10B981),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Verify & Rate",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Capture and Verify Button
                Button(
                    onClick = {
                        val capture = imageCapture
                        if (capture == null) {
                            cameraError = "Camera initializing..."
                            return@Button
                        }

                        isAnalyzing = true
                        analysisStatusText = "Capturing high-resolution still..."

                        capture.takePicture(
                            cameraExecutor,
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                                    try {
                                        val rot = imageProxy.imageInfo.rotationDegrees
                                        val rawBitmap = imageProxy.toBitmap()
                                        imageProxy.close()

                                        val uprightBitmap = if (rot != 0) {
                                            val matrix = Matrix().apply { postRotate(rot.toFloat()) }
                                            Bitmap.createBitmap(
                                                rawBitmap,
                                                0,
                                                0,
                                                rawBitmap.width,
                                                rawBitmap.height,
                                                matrix,
                                                true
                                            ).also {
                                                if (it !== rawBitmap) rawBitmap.recycle()
                                            }
                                        } else {
                                            rawBitmap
                                        }

                                        val cropped = IcScannerEngine.cropBitmapToRoi(
                                            uprightBitmap = uprightBitmap,
                                            viewWidth = latestViewSize.width.toFloat(),
                                            viewHeight = latestViewSize.height.toFloat(),
                                            widthFraction = latestWidthFrac,
                                            heightFraction = latestHeightFrac
                                        )
                                        if (cropped !== uprightBitmap) uprightBitmap.recycle()

                                        scope.launch {
                                            val result = if (latestMultiChipMode) {
                                                IcScannerEngine.processMultiChipBoardImage(cropped)
                                            } else {
                                                IcScannerEngine.processCapturedChipImage(
                                                    bitmap = cropped,
                                                    memoryOnly = latestMemoryOnly
                                                )
                                            }
                                            cropped.recycle()
                                            scanResult = result
                                            isAnalyzing = false
                                        }
                                    } catch (e: Exception) {
                                        Log.e(TAG, "Error cropping capture: ${e.message}", e)
                                        imageProxy.close()
                                        isAnalyzing = false
                                        scanResult = IcScanResult.Error("Failed to process image: ${e.localizedMessage}")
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
                        .fillMaxWidth()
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
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            isAnalyzing -> "Scanning..."
                            multiChipMode -> if (isUrdu) "مکمل بورڈ اسکین کریں (صرف اسٹوریج ریٹ)" else "Scan Full Board (Storage Rate Only)"
                            else -> "Capture & Verify IC Part #"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Assistance: Photo Picker + Manual Entry
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFF0EA5E9).copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.45f)),
                        modifier = Modifier
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("scanner_pick_photo_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Pick Photo",
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (multiChipMode) "Board Photo" else "Gallery Photo",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF38BDF8)
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { showManualInput = !showManualInput }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (multiChipMode) "Multi Codes" else "Manual Entry",
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                if (showManualInput) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = manualQuery,
                        onValueChange = { manualQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = if (multiChipMode) "KM3V6001CM, CXDB8CCAM, MT6768"
                                else "e.g. KM8V8001JM or H9HP52A",
                                color = Color(0xFF64748B),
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

            } else {
                // Verified / MultiChipBoard / Unrecognized Result Panel
                when (val result = scanResult) {
                    is IcScanResult.Verified -> {
                        VerifiedChipResultView(
                            result = result,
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
                            onRetry = {
                                scanResult = null
                                liveDetectedCandidate = null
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
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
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

/**
 * Clean card shown when laser mark is 100% verified against IC database or strict syntax
 */
@Composable
private fun VerifiedChipResultView(
    result: IcScanResult.Verified,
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

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    } catch (e: Exception) {
        Log.e(TAG, "Photo Picker decode failed: ${e.message}", e)
        null
    }
}
