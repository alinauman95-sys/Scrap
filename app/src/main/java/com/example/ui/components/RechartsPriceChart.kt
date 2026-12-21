package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PriceTrendPoint
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RateDownRed
import com.example.ui.theme.RateUpGreen
import kotlin.math.roundToInt

private fun formatAxisPrice(value: Double): String {
    return when {
        value >= 100_000.0 -> {
            val k = value / 1000.0
            if (k % 1.0 == 0.0) "${k.roundToInt()}k" else "${"%.1f".format(k)}k"
        }
        value >= 10_000.0 -> {
            val k = value / 1000.0
            "${"%.1f".format(k)}k"
        }
        else -> "%,.0f".format(value)
    }
}

private fun formatSignedDeltaPkr(value: Double): String {
    val rounded = value.roundToInt()
    return when {
        rounded > 0 -> "+${"%,d".format(rounded)} PKR"
        rounded < 0 -> "-${"%,d".format(-rounded)} PKR"
        else -> "0 PKR"
    }
}

/**
 * High-end interactive Recharts-style Area & Spline Price Chart for Compose.
 * Features:
 * - Smooth Cubic Bézier curve interpolations
 * - Dual-tone gradient area under-fill
 * - Cartesian grid lines with price thresholds
 * - Touch scrubber cursor with active tooltip
 * - Peak & Trough markers
 */
@Composable
fun RechartsPriceChart(
    points: List<PriceTrendPoint>,
    unit: String,
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.primary,
    fillGradientColors: List<Color> = listOf(
        lineColor.copy(alpha = 0.30f),
        lineColor.copy(alpha = 0.04f),
        Color.Transparent
    )
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(240.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No trend data available", style = MaterialTheme.typography.bodyMedium)
        }
        return
    }

    var selectedIndex by remember(points) { mutableStateOf<Int?>(points.lastIndex) }
    val safeSelectedIdx = (selectedIndex ?: points.lastIndex).coerceIn(0, points.lastIndex)
    val activePoint = points[safeSelectedIdx]
    val dotCoreColor = MaterialTheme.colorScheme.surface

    val prices = points.map { it.pricePkr }
    val rawMin = prices.minOrNull() ?: 0.0
    val rawMax = prices.maxOrNull() ?: 100.0
    val paddingSpan = ((rawMax - rawMin) * 0.14).coerceAtLeast(10.0)
    val chartMin = (rawMin - paddingSpan).coerceAtLeast(0.0)
    val chartMax = rawMax + paddingSpan
    val priceRange = (chartMax - chartMin).coerceAtLeast(1.0)

    val gridLevels = listOf(
        chartMax,
        chartMin + priceRange * 0.75,
        chartMin + priceRange * 0.50,
        chartMin + priceRange * 0.25,
        chartMin
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
            .testTag("recharts_trend_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Interactive Scrubber Header / Tooltip HUD
            ActivePointTooltipHud(
                activePoint = activePoint,
                activeDayPosition = safeSelectedIdx + 1,
                totalDays = points.size,
                unit = unit,
                lineColor = lineColor
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Main Canvas with Cartesian Grid & Bézier Curves
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                // Y-Axis Price Scale Labels — vertically aligned with Canvas grid padding
                Column(
                    modifier = Modifier
                        .width(52.dp)
                        .fillMaxHeight()
                        .padding(top = 6.dp, bottom = 14.dp, end = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.End
                ) {
                    gridLevels.forEach { priceVal ->
                        Text(
                            text = formatAxisPrice(priceVal),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }

                // Smooth Compose Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 56.dp, end = 12.dp, top = 12.dp, bottom = 20.dp)
                        .testTag("recharts_canvas")
                        .pointerInput(points) {
                            detectTapGestures { offset ->
                                val count = points.size
                                if (count > 1 && size.width > 0) {
                                    val stepX = size.width / (count - 1).toFloat()
                                    val idx = (offset.x / stepX).roundToInt().coerceIn(0, count - 1)
                                    selectedIndex = idx
                                }
                            }
                        }
                        .pointerInput(points) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val count = points.size
                                    if (count > 1 && size.width > 0) {
                                        val stepX = size.width / (count - 1).toFloat()
                                        val idx = (offset.x / stepX).roundToInt().coerceIn(0, count - 1)
                                        selectedIndex = idx
                                    }
                                },
                                onDrag = { change, _ ->
                                    val count = points.size
                                    if (count > 1 && size.width > 0) {
                                        change.consume()
                                        val stepX = size.width / (count - 1).toFloat()
                                        val idx = (change.position.x / stepX).roundToInt().coerceIn(0, count - 1)
                                        selectedIndex = idx
                                    }
                                }
                            )
                        }
                ) {
                    val width = size.width
                    val height = size.height
                    val count = points.size
                    if (count < 2 || width <= 0f || height <= 0f) return@Canvas

                    val stepX = width / (count - 1).toFloat()

                    // 1. Draw Cartesian Grid Lines (horizontal dashed)
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                    val gridColor = Color.Gray.copy(alpha = 0.20f)
                    for (i in 0..4) {
                        val y = height * (i / 4f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1f,
                            pathEffect = dashEffect
                        )
                    }

                    // Compute (x, y) coordinates for all points
                    val coords = points.mapIndexed { i, pt ->
                        val x = i * stepX
                        val normalizedY = ((pt.pricePkr - chartMin) / priceRange).toFloat().coerceIn(0f, 1f)
                        val y = height - (normalizedY * height)
                        Offset(x, y)
                    }

                    // 2. Build Smooth Cubic Bézier Curve Path
                    val splinePath = Path()
                    val fillPath = Path()

                    splinePath.moveTo(coords[0].x, coords[0].y)
                    fillPath.moveTo(coords[0].x, height)
                    fillPath.lineTo(coords[0].x, coords[0].y)

                    for (i in 0 until coords.size - 1) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val controlX = (p0.x + p1.x) / 2f
                        splinePath.cubicTo(
                            x1 = controlX, y1 = p0.y,
                            x2 = controlX, y2 = p1.y,
                            x3 = p1.x, y3 = p1.y
                        )
                        fillPath.cubicTo(
                            x1 = controlX, y1 = p0.y,
                            x2 = controlX, y2 = p1.y,
                            x3 = p1.x, y3 = p1.y
                        )
                    }

                    fillPath.lineTo(coords.last().x, height)
                    fillPath.close()

                    // 3. Draw Area Fill (Recharts gradient fill)
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = fillGradientColors,
                            startY = 0f,
                            endY = height
                        )
                    )

                    // 4. Draw Smooth Spline Stroke
                    drawPath(
                        path = splinePath,
                        color = lineColor,
                        style = Stroke(
                            width = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )

                    // 5. Draw Baseline/Peak markers on min and max
                    val maxIdx = points.indexOfFirst { it.pricePkr == rawMax }
                    val minIdx = points.indexOfFirst { it.pricePkr == rawMin }
                    if (maxIdx in coords.indices) {
                        drawCircle(
                            color = lineColor,
                            radius = 4.5.dp.toPx(),
                            center = coords[maxIdx]
                        )
                        drawCircle(
                            color = dotCoreColor,
                            radius = 2.dp.toPx(),
                            center = coords[maxIdx]
                        )
                    }
                    if (minIdx in coords.indices && minIdx != maxIdx) {
                        drawCircle(
                            color = lineColor.copy(alpha = 0.55f),
                            radius = 4.dp.toPx(),
                            center = coords[minIdx],
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }

                    // 6. Draw Active Touch Scrubber Cursor & Target Dot
                    if (safeSelectedIdx in coords.indices) {
                        val activeCoord = coords[safeSelectedIdx]

                        // Vertical Scrubber Dashed Line
                        drawLine(
                            color = lineColor.copy(alpha = 0.85f),
                            start = Offset(activeCoord.x, 0f),
                            end = Offset(activeCoord.x, height),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = dashEffect
                        )

                        // Outer Pulse Halo
                        drawCircle(
                            color = lineColor.copy(alpha = 0.22f),
                            radius = 10.dp.toPx(),
                            center = activeCoord
                        )

                        // Inner Glow Ring
                        drawCircle(
                            color = lineColor,
                            radius = 5.5.dp.toPx(),
                            center = activeCoord
                        )

                        // Center Surface Core (matches both light & dark themes)
                        drawCircle(
                            color = dotCoreColor,
                            radius = 2.5.dp.toPx(),
                            center = activeCoord
                        )
                    }
                }
            }

            // X-Axis Timeline Dates (Bottom)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 56.dp, end = 12.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (points.isNotEmpty()) {
                    Text(
                        text = points.first().dateStr,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (points.size >= 3) {
                        val midIdx = points.size / 2
                        Text(
                            text = points[midIdx].dateStr,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = points.last().dateStr,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = lineColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Chart Interaction Hint Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = lineColor
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Slide finger across chart to scrub daily rates & mandi trends",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ActivePointTooltipHud(
    activePoint: PriceTrendPoint,
    activeDayPosition: Int,
    totalDays: Int,
    unit: String,
    lineColor: Color
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(lineColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${activePoint.dateStr} (Day $activeDayPosition of $totalDays)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Rs. ${"%,.0f".format(activePoint.pricePkr)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                val roundedDelta = activePoint.changeFromPrevPkr.roundToInt()
                val badgeBg = when {
                    roundedDelta > 0 -> RateUpGreen.copy(alpha = 0.16f)
                    roundedDelta < 0 -> RateDownRed.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val badgeBorder = when {
                    roundedDelta > 0 -> RateUpGreen.copy(alpha = 0.55f)
                    roundedDelta < 0 -> RateDownRed.copy(alpha = 0.55f)
                    else -> MaterialTheme.colorScheme.outline
                }
                val badgeText = when {
                    roundedDelta > 0 -> RateUpGreen
                    roundedDelta < 0 -> RateDownRed
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeBorder)
                ) {
                    Text(
                        text = formatSignedDeltaPkr(activePoint.changeFromPrevPkr),
                        color = badgeText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "/ $unit",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
