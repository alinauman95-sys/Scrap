package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.PosInvoice
import com.example.data.repository.ScrapRepository
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Generates crisp, high-contrast 576px (58mm/72mm standard Bluetooth thermal printer width)
 * monochrome receipt PNG images with scannable official verification QR seals (MLK-...) or
 * clear "UNVERIFIED ESTIMATE" stamps (EST-...), ready for RawBT/Bluetooth thermal printers,
 * WhatsApp image sharing, or zero-permission MediaStore gallery saving.
 */
object ThermalReceiptImageGenerator {

    const val RECEIPT_WIDTH_PX = 576
    private const val MARGIN_X = 24f
    private const val CONTENT_WIDTH = RECEIPT_WIDTH_PX - (MARGIN_X * 2f)

    private fun wrapTextLines(text: String, paint: Paint, maxWidth: Float): List<String> {
        val clean = text.trim()
        if (clean.isEmpty()) return listOf("")
        val lines = mutableListOf<String>()
        var remaining = clean
        while (remaining.isNotEmpty()) {
            val count = paint.breakText(remaining, true, maxWidth, null).coerceAtLeast(1)
            if (count >= remaining.length) {
                lines.add(remaining)
                break
            }
            var splitAt = remaining.lastIndexOf(' ', count - 1)
            if (splitAt <= 0) splitAt = count
            lines.add(remaining.substring(0, splitAt).trimEnd())
            remaining = remaining.substring(splitAt).trimStart()
        }
        return lines
    }

    private fun formatQty(qty: Double, unit: String): String {
        val qtyNum = if (qty % 1.0 == 0.0) qty.toInt().toString() else String.format(Locale.US, "%.2f", qty)
        val shortUnit = when {
            unit.contains("Piece", ignoreCase = true) -> "pcs"
            unit.contains("KG", ignoreCase = true) -> "kg"
            unit.contains("Gram", ignoreCase = true) -> "g"
            else -> unit.take(4)
        }
        return "$qtyNum $shortUnit"
    }

    fun generateThermalReceiptBitmap(invoice: PosInvoice): Bitmap {
        val isOfficial = invoice.isOfficialVerified()
        val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
        val shopLocation = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION }
        val dateStr = SimpleDateFormat("dd-MM-yyyy hh:mm a", Locale.getDefault()).format(Date(invoice.timestamp))

        // Crisp high-contrast black-on-white thermal ink paints
        val black = Color.BLACK
        val darkGray = Color.rgb(30, 41, 59)
        val midGray = Color.rgb(71, 85, 105)

        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isOfficial) Color.WHITE else black
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val shopTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val centerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkGray
            textSize = 15.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        val centerBoldMonoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = 16.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val metaBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = 17f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkGray
            textSize = 16f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val tableHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val itemNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = 16.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val itemSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = midGray
            textSize = 14.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val itemTotalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = 17.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val totalLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkGray
            textSize = 17f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val totalValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = 17.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val netLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val netValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val dashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            strokeWidth = 2f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(10f, 6f), 0f)
        }
        val solidLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            strokeWidth = 2.5f
            style = Paint.Style.STROKE
        }
        val fillBlackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            style = Paint.Style.FILL
        }
        val qrBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = black
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }

        // Precompute wrapped item lines & extra totals rows to compute exact bitmap height
        val nameColMaxW = CONTENT_WIDTH - 160f
        val wrappedItems = invoice.items.map { item ->
            val lines = wrapTextLines(item.name, itemNamePaint, nameColMaxW).take(3)
            item to lines
        }

        val custWrappedLines = wrapTextLines(
            "CUST: ${invoice.customerName} (${invoice.customerCity})",
            metaBoldPaint,
            CONTENT_WIDTH
        ).take(2)

        // Dynamic height calculation
        var calcH = 26f
        calcH += 46f // Verification Banner
        if (!isOfficial) calcH += 22f
        calcH += 14f
        calcH += 28f // Shop Name
        calcH += 22f // Location
        calcH += 20f // Phones 1-2
        calcH += 20f // Phone 3
        calcH += 18f // Dashed divider
        calcH += 24f // Bill ID
        calcH += 22f // Date
        calcH += custWrappedLines.size * 22f
        calcH += 22f // Phone
        calcH += 22f // Type + Mode
        calcH += 16f // Dashed divider
        calcH += 32f // Table header
        calcH += 10f
        wrappedItems.forEach { (_, lines) ->
            calcH += (lines.size * 21f) + 24f + 10f
        }
        if (wrappedItems.isEmpty()) {
            calcH += 36f
        }
        calcH += 16f // Solid divider
        calcH += 26f // Gross total
        if (invoice.totalDeductionPkr > 0) calcH += 26f
        calcH += 14f
        calcH += 34f // Net Payable
        calcH += 14f
        calcH += 26f // Amount paid
        if (invoice.balanceDuePkr > 0) calcH += 26f
        if (invoice.previousKhataBalancePkr > 0) calcH += 26f
        if (invoice.totalKhataBalancePkr > 0 || invoice.previousKhataBalancePkr > 0) calcH += 28f
        calcH += 20f // Verification block spacer
        calcH += if (isOfficial) 196f else 84f // QR Seal block or Unverified Estimate block
        calcH += 56f // Footer

        val finalHeight = calcH.toInt().coerceIn(520, 6000)
        val bitmap = Bitmap.createBitmap(RECEIPT_WIDTH_PX, finalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        var y = 24f

        // 1. Top Verification Banner (Official vs Unverified)
        if (isOfficial) {
            val badgeRect = RectF(MARGIN_X, y, RECEIPT_WIDTH_PX - MARGIN_X, y + 40f)
            canvas.drawRoundRect(badgeRect, 6f, 6f, fillBlackPaint)
            canvas.drawText("✓ VERIFIED OFFICIAL POS BILL", RECEIPT_WIDTH_PX / 2f, y + 27f, badgeTextPaint)
            y += 52f
        } else {
            val badgeRect = RectF(MARGIN_X, y, RECEIPT_WIDTH_PX - MARGIN_X, y + 58f)
            canvas.drawRoundRect(badgeRect, 6f, 6f, dashedPaint)
            canvas.drawText("⚠ UNVERIFIED SELF-ESTIMATE", RECEIPT_WIDTH_PX / 2f, y + 25f, badgeTextPaint)
            canvas.drawText(
                "NOT AN OFFICIAL DEALER RECEIPT",
                RECEIPT_WIDTH_PX / 2f,
                y + 47f,
                centerBoldMonoPaint.apply { textSize = 14.5f }
            )
            y += 70f
        }

        // 2. Shop Details
        canvas.drawText(shopName.uppercase(Locale.ROOT).take(32), RECEIPT_WIDTH_PX / 2f, y + 20f, shopTitlePaint)
        y += 28f
        canvas.drawText(shopLocation.take(44), RECEIPT_WIDTH_PX / 2f, y + 14f, centerSubPaint)
        y += 21f
        val o1Name = ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }
        val o1Phone = ScrapRepository.dealerPhone1.value.ifBlank { ScrapRepository.DEALER_PHONE_1 }
        val o2Name = ScrapRepository.dealerOwner2.value.ifBlank { ScrapRepository.DEALER_OWNER_2 }
        val o2Phone = ScrapRepository.dealerPhone2.value.ifBlank { ScrapRepository.DEALER_PHONE_2 }
        val o3Name = ScrapRepository.dealerOwner3.value.ifBlank { ScrapRepository.DEALER_OWNER_3 }
        val o3Phone = ScrapRepository.dealerPhone3.value.ifBlank { ScrapRepository.DEALER_PHONE_3 }
        canvas.drawText("$o1Name: $o1Phone | $o2Name: $o2Phone", RECEIPT_WIDTH_PX / 2f, y + 14f, centerSubPaint.apply { textSize = 14.5f })
        y += 20f
        canvas.drawText("$o3Name: $o3Phone", RECEIPT_WIDTH_PX / 2f, y + 14f, centerSubPaint)
        y += 20f

        canvas.drawLine(MARGIN_X, y + 4f, RECEIPT_WIDTH_PX - MARGIN_X, y + 4f, dashedPaint)
        y += 16f

        // 3. Invoice Metadata
        canvas.drawText(
            if (isOfficial) "BILL NO: ${invoice.invoiceId}" else "EST REF: ${invoice.invoiceId}",
            MARGIN_X,
            y + 16f,
            metaBoldPaint
        )
        y += 24f
        canvas.drawText("DATE:    $dateStr", MARGIN_X, y + 15f, metaPaint)
        y += 22f
        custWrappedLines.forEach { line ->
            canvas.drawText(line, MARGIN_X, y + 15f, metaBoldPaint)
            y += 22f
        }
        canvas.drawText("PHONE:   ${invoice.customerPhone}", MARGIN_X, y + 15f, metaPaint)
        y += 22f
        canvas.drawText("TYPE:    ${invoice.transactionType} [${invoice.paymentStatus}]", MARGIN_X, y + 15f, metaPaint.apply { textSize = 14.5f })
        y += 20f

        // 4. Itemized Table Header
        val tblRect = RectF(MARGIN_X, y + 4f, RECEIPT_WIDTH_PX - MARGIN_X, y + 34f)
        canvas.drawRect(tblRect, fillBlackPaint)
        canvas.drawText("#  ITEM / QTY x RATE", MARGIN_X + 8f, y + 24f, tableHeaderPaint)
        canvas.drawText(
            "TOTAL",
            RECEIPT_WIDTH_PX - MARGIN_X - 8f,
            y + 24f,
            tableHeaderPaint.apply { textAlign = Paint.Align.RIGHT }
        )
        tableHeaderPaint.textAlign = Paint.Align.LEFT
        y += 44f

        // 5. Item Rows
        if (wrappedItems.isEmpty()) {
            canvas.drawText("No line items", RECEIPT_WIDTH_PX / 2f, y + 18f, centerSubPaint)
            y += 32f
        } else {
            wrappedItems.forEachIndexed { idx, (item, nameLines) ->
                val startY = y
                nameLines.forEachIndexed { lineIdx, line ->
                    val prefix = if (lineIdx == 0) "${idx + 1}. " else "   "
                    canvas.drawText("$prefix$line", MARGIN_X + 2f, y + 16f, itemNamePaint)
                    y += 21f
                }
                val qtyStr = formatQty(item.quantity, item.unit)
                val cutStr = if (item.deductionPercent > 0) " (-${item.deductionPercent.toInt()}%)" else ""
                canvas.drawText(
                    "   $qtyStr x Rs.${item.unitPricePkr.toInt()}$cutStr",
                    MARGIN_X + 2f,
                    y + 14f,
                    itemSubPaint
                )
                canvas.drawText(
                    "Rs.${item.netTotal.toInt()}",
                    RECEIPT_WIDTH_PX - MARGIN_X - 2f,
                    startY + 18f,
                    itemTotalPaint
                )
                y += 22f
                canvas.drawLine(MARGIN_X, y + 2f, RECEIPT_WIDTH_PX - MARGIN_X, y + 2f, dashedPaint)
                y += 10f
            }
        }

        // 6. Totals Summary
        y += 4f
        canvas.drawLine(MARGIN_X, y, RECEIPT_WIDTH_PX - MARGIN_X, y, solidLinePaint)
        y += 22f

        canvas.drawText("GROSS TOTAL:", MARGIN_X, y, totalLabelPaint)
        canvas.drawText("Rs. ${invoice.grossTotalPkr.toInt()}", RECEIPT_WIDTH_PX - MARGIN_X, y, totalValuePaint)
        y += 25f

        if (invoice.totalDeductionPkr > 0) {
            canvas.drawText("DEDUCTIONS:", MARGIN_X, y, totalLabelPaint)
            canvas.drawText("-Rs. ${invoice.totalDeductionPkr.toInt()}", RECEIPT_WIDTH_PX - MARGIN_X, y, totalValuePaint)
            y += 25f
        }

        canvas.drawLine(MARGIN_X, y - 8f, RECEIPT_WIDTH_PX - MARGIN_X, y - 8f, solidLinePaint)
        y += 18f
        canvas.drawText("NET PAYABLE:", MARGIN_X, y, netLabelPaint)
        canvas.drawText("Rs. ${invoice.netPayablePkr.toInt()} PKR", RECEIPT_WIDTH_PX - MARGIN_X, y, netValuePaint)
        y += 12f
        canvas.drawLine(MARGIN_X, y, RECEIPT_WIDTH_PX - MARGIN_X, y, solidLinePaint)
        y += 24f

        canvas.drawText("AMOUNT PAID:", MARGIN_X, y, totalLabelPaint)
        canvas.drawText("Rs. ${invoice.amountPaidPkr.toInt()}", RECEIPT_WIDTH_PX - MARGIN_X, y, totalValuePaint)
        y += 25f

        if (invoice.balanceDuePkr > 0) {
            canvas.drawText("BILL UDHAAR DUE:", MARGIN_X, y, metaBoldPaint)
            canvas.drawText("Rs. ${invoice.balanceDuePkr.toInt()}", RECEIPT_WIDTH_PX - MARGIN_X, y, totalValuePaint)
            y += 25f
        }
        if (invoice.previousKhataBalancePkr > 0) {
            canvas.drawText("PREV KHATA DUE:", MARGIN_X, y, totalLabelPaint)
            canvas.drawText("Rs. ${invoice.previousKhataBalancePkr.toInt()}", RECEIPT_WIDTH_PX - MARGIN_X, y, totalValuePaint)
            y += 25f
        }
        if (invoice.totalKhataBalancePkr > 0) {
            canvas.drawText("TOTAL KHATA DUE:", MARGIN_X, y, metaBoldPaint)
            canvas.drawText("Rs. ${invoice.totalKhataBalancePkr.toInt()}", RECEIPT_WIDTH_PX - MARGIN_X, y, totalValuePaint)
            y += 26f
        } else if (invoice.previousKhataBalancePkr > 0) {
            canvas.drawText("KHATA STATUS:", MARGIN_X, y, metaBoldPaint)
            canvas.drawText("CLEAR (Rs. 0)", RECEIPT_WIDTH_PX - MARGIN_X, y, totalValuePaint)
            y += 26f
        }

        // 7. Verification QR Block (Official MLK-... vs Unverified Estimate Box)
        y += 8f
        if (isOfficial) {
            val qrPayload = invoice.buildVerificationQrPayload()
            val sealCode = invoice.verificationCode()
            val boxTop = y
            val boxBottom = y + 180f
            canvas.drawRoundRect(
                RectF(MARGIN_X, boxTop, RECEIPT_WIDTH_PX - MARGIN_X, boxBottom),
                8f,
                8f,
                qrBorderPaint
            )

            val qrSize = 152
            val qrBmp = AppInviteHelper.generateQrBitmap(
                content = qrPayload,
                sizePx = qrSize,
                foregroundColor = black,
                backgroundColor = Color.WHITE
            )
            if (qrBmp != null) {
                val dst = Rect(
                    (MARGIN_X + 12f).toInt(),
                    (boxTop + 14f).toInt(),
                    (MARGIN_X + 12f + qrSize).toInt(),
                    (boxTop + 14f + qrSize).toInt()
                )
                canvas.drawBitmap(qrBmp, null, dst, null)
                qrBmp.recycle()
            }

            val textX = MARGIN_X + qrSize + 24f
            canvas.drawText("SCAN TO VERIFY BILL", textX, boxTop + 40f, metaBoldPaint.apply { textSize = 16.5f })
            canvas.drawText("BILL ID:", textX, boxTop + 68f, itemSubPaint.apply { textSize = 14f })
            canvas.drawText(invoice.invoiceId, textX, boxTop + 88f, metaBoldPaint.apply { textSize = 15.5f })
            canvas.drawText("SECURITY SEAL:", textX, boxTop + 116f, itemSubPaint)
            canvas.drawText(sealCode, textX, boxTop + 138f, metaBoldPaint.apply { textSize = 18f })
            canvas.drawText("Admin Verified Trade Bill", textX, boxTop + 162f, itemSubPaint)

            y = boxBottom + 14f
        } else {
            val boxTop = y
            val boxBottom = y + 72f
            canvas.drawRoundRect(
                RectF(MARGIN_X, boxTop, RECEIPT_WIDTH_PX - MARGIN_X, boxBottom),
                8f,
                8f,
                dashedPaint
            )
            canvas.drawText(
                "NO OFFICIAL QR SEAL — ESTIMATE ONLY",
                RECEIPT_WIDTH_PX / 2f,
                boxTop + 30f,
                centerBoldMonoPaint.apply { textSize = 16f }
            )
            canvas.drawText(
                "Official MLK- Dealer Bill Required at Counter",
                RECEIPT_WIDTH_PX / 2f,
                boxTop + 54f,
                centerSubPaint.apply { textSize = 14f }
            )
            y = boxBottom + 12f
        }

        // 8. Footer
        canvas.drawText(
            if (isOfficial) "* SHUKRIYA FOR YOUR SCRAP TRADE *" else "* RATE ESTIMATE FOR REFERENCE ONLY *",
            RECEIPT_WIDTH_PX / 2f,
            y + 18f,
            centerBoldMonoPaint.apply { textSize = 14.5f }
        )

        return bitmap
    }

    private fun getCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "thermal_receipts")
        if (!dir.exists()) dir.mkdirs()
        val cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        dir.listFiles()?.forEach { f ->
            if (f.isFile && f.lastModified() < cutoff) runCatching { f.delete() }
        }
        return dir
    }

    fun saveThermalReceiptPngCache(
        context: Context,
        invoice: PosInvoice,
        bitmap: Bitmap? = null
    ): File? {
        return try {
            val ownsBitmap = bitmap == null
            val bmp = bitmap ?: generateThermalReceiptBitmap(invoice)
            val safeId = InputSanitizer.sanitizeDocId(invoice.invoiceId, fallback = "receipt", maxLen = 64)
            val file = File(getCacheDir(context), "Malik_Thermal_${safeId}.png")
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (ownsBitmap && !bmp.isRecycled) {
                bmp.recycle()
            }
            file
        } catch (e: Exception) {
            android.util.Log.w("ThermalReceiptImg", "Failed to write thermal receipt PNG: ${e.message}")
            null
        }
    }

    /**
     * Shares the thermal receipt as a crisp PNG image (`image/png`) via FileProvider.
     * Directly compatible with Bluetooth thermal printer drivers (RawBT / FunPrint / Thermer)
     * as well as WhatsApp Image sharing.
     */
    fun shareThermalReceiptImage(
        context: Context,
        invoice: PosInvoice,
        bitmap: Bitmap? = null
    ) {
        val file = saveThermalReceiptPngCache(context, invoice, bitmap)
        if (file == null || !file.exists()) {
            Toast.makeText(context, "Could not generate thermal receipt image.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val title = if (invoice.isOfficialVerified()) {
                "Verified POS Thermal Receipt ${invoice.invoiceId}"
            } else {
                "Customer Estimate Image ${invoice.invoiceId}"
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "$title — ${invoice.customerName} (Net Payable: Rs. ${invoice.netPayablePkr.toInt()} PKR)"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Print Thermal / Share Receipt Image")
            if (context !is android.app.Activity) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "Thermal receipt image ready: ${file.name}", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Saves the thermal receipt PNG cleanly into device Pictures/MalikScrapBills on Android 10+
     * with ZERO runtime storage permissions required (Play Policy compliant).
     */
    fun saveThermalReceiptToGallery(
        context: Context,
        invoice: PosInvoice,
        bitmap: Bitmap? = null
    ): Boolean {
        val safeId = InputSanitizer.sanitizeDocId(invoice.invoiceId, fallback = "receipt", maxLen = 64)
        val fileName = "Malik_Thermal_${safeId}.png"
        val ownsBitmap = bitmap == null
        val bmp = bitmap ?: generateThermalReceiptBitmap(invoice)

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MalikScrapBills")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return false
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                            return false
                        }
                    } ?: return false
                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    Toast.makeText(
                        context,
                        "Thermal bill saved to Pictures/MalikScrapBills/$fileName",
                        Toast.LENGTH_LONG
                    ).show()
                    true
                } catch (e: Exception) {
                    runCatching { resolver.delete(uri, null, null) }
                    Toast.makeText(context, "Could not save receipt image.", Toast.LENGTH_SHORT).show()
                    false
                }
            } else {
                // Zero-permission fallback on older Android versions: share/save cached PNG
                shareThermalReceiptImage(context, invoice, bmp)
                true
            }
        } finally {
            if (ownsBitmap && !bmp.isRecycled) {
                bmp.recycle()
            }
        }
    }
}
