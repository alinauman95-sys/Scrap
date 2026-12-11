package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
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
 * 100% Offline Android PDF Invoice Generator & System Printer (zero API cost).
 * Generates crisp A4 business invoices for sharing on WhatsApp or printing on Wi-Fi/Bluetooth printers.
 */
object InvoicePdfPrinter {

    private fun findActivity(context: Context): Activity? {
        var ctx: Context? = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    fun buildInvoicePdfDocument(invoice: PosInvoice): PdfDocument {
        val document = PdfDocument()
        val pageWidth = 595 // A4 width in points (72 dpi)
        val pageHeight = 842 // A4 height in points

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val margin = 36f
        val contentWidth = pageWidth - margin * 2

        val isOfficial = invoice.isOfficialVerified()
        val bgBannerPaint = Paint().apply {
            color = if (isOfficial) Color.rgb(5, 150, 105) else Color.rgb(180, 83, 9)
            style = Paint.Style.FILL
        }
        val boxBgPaint = Paint().apply {
            color = Color.rgb(248, 250, 252)
            style = Paint.Style.FILL
        }
        val boxBorderPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 1f
        }
        val headerTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val headerSubPaint = Paint().apply {
            color = Color.rgb(209, 250, 229)
            textSize = 10.5f
            isAntiAlias = true
        }
        val titleDarkPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(51, 65, 85)
            textSize = 10.5f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 9.5f
            isAntiAlias = true
        }
        val accentPaint = Paint().apply {
            color = Color.rgb(5, 150, 105)
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val redPaint = Paint().apply {
            color = Color.rgb(220, 38, 38)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        val shopName = ScrapRepository.dealerName.value.ifBlank { ScrapRepository.DEALER_NAME }
        val shopLocation = ScrapRepository.dealerLocation.value.ifBlank { ScrapRepository.DEALER_LOCATION }
        val o1Name = ScrapRepository.dealerOwner1.value.ifBlank { ScrapRepository.DEALER_OWNER_1 }
        val o1Phone = ScrapRepository.dealerPhone1.value.ifBlank { ScrapRepository.DEALER_PHONE_1 }
        val o2Name = ScrapRepository.dealerOwner2.value.ifBlank { ScrapRepository.DEALER_OWNER_2 }
        val o2Phone = ScrapRepository.dealerPhone2.value.ifBlank { ScrapRepository.DEALER_PHONE_2 }
        val o3Name = ScrapRepository.dealerOwner3.value.ifBlank { ScrapRepository.DEALER_OWNER_3 }
        val o3Phone = ScrapRepository.dealerPhone3.value.ifBlank { ScrapRepository.DEALER_PHONE_3 }

        // 1. Header Banner
        val bannerRect = RectF(0f, 0f, pageWidth.toFloat(), 96f)
        canvas.drawRect(bannerRect, bgBannerPaint)

        canvas.drawText(
            if (isOfficial) "${shopName.uppercase(Locale.US).take(32)} • VERIFIED POS" else "CUSTOMER SELF-ESTIMATE SLIP (UNVERIFIED)",
            margin,
            36f,
            headerTitlePaint.apply { textSize = if (isOfficial) 18.5f else 17f }
        )
        canvas.drawText(
            if (isOfficial) "Location: $shopLocation" else "ESTIMATE ONLY — NOT AN OFFICIAL DEALER BILL",
            margin,
            55f,
            headerSubPaint
        )
        canvas.drawText(
            "$o1Name: $o1Phone  |  $o2Name: $o2Phone  |  $o3Name: $o3Phone",
            margin,
            74f,
            headerSubPaint
        )

        var y = 118f

        // 2. Invoice Info & Customer Box
        val infoBox = RectF(margin, y, pageWidth - margin, y + 82f)
        canvas.drawRoundRect(infoBox, 8f, 8f, boxBgPaint)
        canvas.drawRoundRect(infoBox, 8f, 8f, boxBorderPaint)

        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(invoice.timestamp))
        canvas.drawText(
            if (isOfficial) "VERIFIED BILL: ${invoice.invoiceId}" else "ESTIMATE REF: ${invoice.invoiceId}",
            margin + 12f,
            y + 22f,
            titleDarkPaint
        )
        canvas.drawText("Date: $dateStr", margin + 12f, y + 38f, bodyPaint)
        canvas.drawText("Type: ${invoice.transactionType}  •  Payment: ${invoice.paymentStatus}", margin + 12f, y + 54f, bodyPaint)

        val rightColX = pageWidth / 2f + 15f
        canvas.drawText("CUSTOMER DETAILS", rightColX, y + 22f, mutedPaint)
        canvas.drawText(invoice.customerName, rightColX, y + 38f, titleDarkPaint)
        canvas.drawText("${invoice.customerPhone}  •  ${invoice.customerCity}", rightColX, y + 54f, bodyPaint)

        y += 104f

        // 3. Table Header
        val tableHeaderRect = RectF(margin, y, pageWidth - margin, y + 24f)
        canvas.drawRoundRect(tableHeaderRect, 4f, 4f, Paint().apply { color = Color.rgb(226, 232, 240) })

        canvas.drawText("#  ITEM DESCRIPTION", margin + 8f, y + 16f, titleDarkPaint.apply { textSize = 10f })
        canvas.drawText("QTY", margin + contentWidth * 0.50f, y + 16f, titleDarkPaint)
        canvas.drawText("RATE", margin + contentWidth * 0.65f, y + 16f, titleDarkPaint)
        canvas.drawText("CUT", margin + contentWidth * 0.78f, y + 16f, titleDarkPaint)
        canvas.drawText("TOTAL", pageWidth - margin - 52f, y + 16f, titleDarkPaint)

        y += 32f

        // 4. Items Rows
        val maxRowsY = pageHeight - 180f
        invoice.items.forEachIndexed { idx, item ->
            if (y > maxRowsY) return@forEachIndexed
            val qtyStr = if (item.quantity % 1.0 == 0.0) "${item.quantity.toInt()} ${item.unit}" else "${item.quantity} ${item.unit}"
            val cutStr = if (item.deductionPercent > 0) "${item.deductionPercent.toInt()}%" else "-"

            canvas.drawText("${idx + 1}. ${item.name.take(34)}", margin + 8f, y + 10f, bodyPaint)
            canvas.drawText(qtyStr, margin + contentWidth * 0.50f, y + 10f, bodyPaint)
            canvas.drawText("Rs.${item.unitPricePkr.toInt()}", margin + contentWidth * 0.65f, y + 10f, bodyPaint)
            canvas.drawText(cutStr, margin + contentWidth * 0.78f, y + 10f, bodyPaint)
            canvas.drawText("Rs.${item.netTotal.toInt()}", pageWidth - margin - 52f, y + 10f, titleDarkPaint)

            y += 18f
            canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
            y += 8f
        }

        y += 12f

        // 5. Totals Summary Box
        val totalsWidth = 250f
        val totalsLeft = pageWidth - margin - totalsWidth
        var extraRows = 0
        if (invoice.totalDeductionPkr > 0) extraRows++
        if (invoice.balanceDuePkr > 0) extraRows++
        if (invoice.previousKhataBalancePkr > 0) extraRows++
        if (invoice.totalKhataBalancePkr > 0 || invoice.previousKhataBalancePkr > 0) extraRows++
        val totalsHeight = 84f + (extraRows * 18f)
        val totalsRect = RectF(totalsLeft, y, pageWidth - margin, y + totalsHeight)
        canvas.drawRoundRect(totalsRect, 8f, 8f, boxBgPaint)
        canvas.drawRoundRect(totalsRect, 8f, 8f, boxBorderPaint)

        var ty = y + 20f
        canvas.drawText("Gross Total:", totalsLeft + 12f, ty, bodyPaint)
        canvas.drawText("Rs. ${invoice.grossTotalPkr.toInt()}", pageWidth - margin - 78f, ty, bodyPaint)
        ty += 18f

        if (invoice.totalDeductionPkr > 0) {
            canvas.drawText("Deductions:", totalsLeft + 12f, ty, redPaint.apply { textSize = 10.5f })
            canvas.drawText("-Rs. ${invoice.totalDeductionPkr.toInt()}", pageWidth - margin - 78f, ty, redPaint)
            ty += 18f
        }

        canvas.drawLine(totalsLeft + 10f, ty - 6f, pageWidth - margin - 10f, ty - 6f, dividerPaint)
        ty += 8f

        canvas.drawText("NET PAYABLE:", totalsLeft + 12f, ty, accentPaint.apply { textSize = 12f })
        canvas.drawText("Rs. ${invoice.netPayablePkr.toInt()} PKR", pageWidth - margin - 92f, ty, accentPaint)
        ty += 20f

        canvas.drawText("Amount Paid:", totalsLeft + 12f, ty, bodyPaint)
        canvas.drawText("Rs. ${invoice.amountPaidPkr.toInt()}", pageWidth - margin - 78f, ty, titleDarkPaint)
        ty += 18f

        if (invoice.balanceDuePkr > 0) {
            canvas.drawText("Bill Due (Udhaar):", totalsLeft + 12f, ty, redPaint.apply { textSize = 10.5f })
            canvas.drawText("Rs. ${invoice.balanceDuePkr.toInt()}", pageWidth - margin - 78f, ty, redPaint)
            ty += 18f
        }
        if (invoice.previousKhataBalancePkr > 0) {
            canvas.drawText("Prev Khata Udhaar:", totalsLeft + 12f, ty, bodyPaint)
            canvas.drawText("Rs. ${invoice.previousKhataBalancePkr.toInt()}", pageWidth - margin - 78f, ty, bodyPaint)
            ty += 18f
        }
        if (invoice.totalKhataBalancePkr > 0) {
            canvas.drawText("TOTAL KHATA DUE:", totalsLeft + 12f, ty, redPaint.apply { textSize = 11f })
            canvas.drawText("Rs. ${invoice.totalKhataBalancePkr.toInt()}", pageWidth - margin - 78f, ty, redPaint)
        } else if (invoice.previousKhataBalancePkr > 0) {
            canvas.drawText("Khata Status:", totalsLeft + 12f, ty, accentPaint.apply { textSize = 10.5f })
            canvas.drawText("CLEAR (Rs. 0)", pageWidth - margin - 78f, ty, accentPaint)
        }

        // 5b. Official Verification QR Seal (Left of Totals Box) vs Unverified Estimate Stamp
        val sealBoxRight = totalsLeft - 16f
        var deferredQrBitmap: android.graphics.Bitmap? = null
        if (sealBoxRight - margin >= 170f) {
            val sealBoxRect = RectF(margin, y, sealBoxRight, y + totalsHeight.coerceAtLeast(112f))
            canvas.drawRoundRect(sealBoxRect, 8f, 8f, boxBgPaint)
            canvas.drawRoundRect(sealBoxRect, 8f, 8f, boxBorderPaint)

            if (isOfficial) {
                val qrSizePx = 180
                val qrBmp = AppInviteHelper.generateQrBitmap(
                    content = invoice.buildVerificationQrPayload(),
                    sizePx = qrSizePx,
                    foregroundColor = Color.rgb(15, 23, 42),
                    backgroundColor = Color.WHITE
                )
                if (qrBmp != null) {
                    val dst = android.graphics.Rect(
                        (margin + 10f).toInt(),
                        (y + 10f).toInt(),
                        (margin + 96f).toInt(),
                        (y + 96f).toInt()
                    )
                    canvas.drawBitmap(qrBmp, null, dst, null)
                    deferredQrBitmap = qrBmp
                }
                val txtX = margin + 106f
                canvas.drawText("VERIFIED QR SEAL", txtX, y + 26f, accentPaint.apply { textSize = 11f })
                canvas.drawText(invoice.verificationCode(), txtX, y + 44f, titleDarkPaint.apply { textSize = 12f })
                canvas.drawText("Bill: ${invoice.invoiceId}", txtX, y + 62f, bodyPaint)
                canvas.drawText("Admin Signed POS Trade", txtX, y + 78f, mutedPaint)
            } else {
                canvas.drawText("UNVERIFIED ESTIMATE", margin + 12f, y + 28f, redPaint.apply { textSize = 11.5f })
                canvas.drawText("No Official QR Seal Issued", margin + 12f, y + 48f, titleDarkPaint.apply { textSize = 10.5f })
                canvas.drawText("Official MLK- Dealer Bill Required", margin + 12f, y + 66f, mutedPaint)
            }
        }

        // 6. Footer Stamp
        val footerY = pageHeight - 40f
        canvas.drawLine(margin, footerY - 14f, pageWidth - margin, footerY - 14f, dividerPaint)
        canvas.drawText(
            if (isOfficial) {
                "Shukriya for trading with $shopName • Admin Verified Trade Receipt (${invoice.invoiceId})"
            } else {
                "Unverified Customer Self-Estimate Only • Official $shopName Bill (MLK-...) Required"
            },
            margin,
            footerY,
            mutedPaint
        )

        document.finishPage(page)
        deferredQrBitmap?.recycle()
        return document
    }

    private fun getInvoiceCacheDir(context: Context): File {
        val dir = File(context.cacheDir, "invoices")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        val cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        dir.listFiles()?.forEach { f ->
            if (f.isFile && f.lastModified() < cutoff) {
                runCatching { f.delete() }
            }
        }
        return dir
    }

    fun saveInvoicePdfFile(context: Context, invoice: PosInvoice): File? {
        return try {
            val safeId = InputSanitizer.sanitizeDocId(invoice.invoiceId, fallback = "bill", maxLen = 64)
            val file = File(getInvoiceCacheDir(context), "Malik_Invoice_${safeId}.pdf")
            val doc = buildInvoicePdfDocument(invoice)
            FileOutputStream(file).use { out ->
                doc.writeTo(out)
            }
            doc.close()
            file
        } catch (e: Exception) {
            android.util.Log.w("InvoicePdfPrinter", "Failed to save PDF invoice: ${e.message}")
            null
        }
    }

    fun shareInvoicePdf(context: Context, invoice: PosInvoice) {
        val file = saveInvoicePdfFile(context, invoice)
        if (file == null || !file.exists()) {
            Toast.makeText(context, "Could not generate PDF invoice.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Malik IC Invoice ${invoice.invoiceId} - ${invoice.customerName}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "POS Bill Invoice ${invoice.invoiceId} (${invoice.customerName}) - Net Payable: Rs. ${invoice.netPayablePkr.toInt()} PKR."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Save / Share PDF Invoice")
            if (context !is android.app.Activity) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "PDF generated: ${file.name}", Toast.LENGTH_LONG).show()
        }
    }

    fun printInvoice(context: Context, invoice: PosInvoice) {
        val activity = findActivity(context)
        val printManager = (activity ?: context).getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "System Print service unavailable. Sharing PDF instead...", Toast.LENGTH_SHORT).show()
            shareInvoicePdf(context, invoice)
            return
        }

        val jobName = "Malik_IC_Bill_${invoice.invoiceId}"
        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    if (cancellationSignal?.isCanceled == true || destination == null) {
                        callback?.onWriteCancelled()
                        return
                    }
                    try {
                        val doc = buildInvoicePdfDocument(invoice)
                        FileOutputStream(destination.fileDescriptor).use { out ->
                            doc.writeTo(out)
                        }
                        doc.close()
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message)
                    }
                }
            },
            null
        )
    }
}
