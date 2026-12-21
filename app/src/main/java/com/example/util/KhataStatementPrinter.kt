package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.repository.ScrapRepository
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 100% Offline Android PdfDocument Generator for Admin Customer Khata Statements.
 */
object KhataStatementPrinter {

    fun buildStatementPdf(
        summary: AdminMandiToolsEngine.CustomerKhataSummary,
        shopName: String,
        dealerPhone: String
    ): PdfDocument {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val margin = 36f
        val contentWidth = pageWidth - margin * 2

        val headerBg = Paint().apply {
            color = Color.rgb(5, 150, 105)
            style = Paint.Style.FILL
        }
        val boxBg = Paint().apply {
            color = Color.rgb(248, 250, 252)
            style = Paint.Style.FILL
        }
        val borderPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = Color.rgb(209, 250, 229)
            textSize = 10.5f
            isAntiAlias = true
        }
        val headingDark = Paint().apply {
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
        val redBoldPaint = Paint().apply {
            color = Color.rgb(185, 28, 28)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        // Top Header
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 88f, headerBg)
        canvas.drawText(shopName.ifBlank { ScrapRepository.DEALER_NAME }, margin, 36f, titlePaint)
        canvas.drawText(
            "OFFICIAL CUSTOMER KHATA / LEDGER STATEMENT • Tel: $dealerPhone",
            margin,
            58f,
            subPaint
        )
        val genDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("Generated: $genDate", margin, 74f, subPaint)

        // Customer Box
        var y = 110f
        canvas.drawRect(margin, y, margin + contentWidth, y + 76f, boxBg)
        canvas.drawRect(margin, y, margin + contentWidth, y + 76f, borderPaint)

        val c = summary.customer
        canvas.drawText("PARTY / CUSTOMER: ${c.name}", margin + 12f, y + 22f, headingDark)
        canvas.drawText("Phone: ${c.phone.ifBlank { "N/A" }}   |   City: ${c.city}", margin + 12f, y + 40f, bodyPaint)
        canvas.drawText(
            "Total Billed: Rs. ${"%,d".format(summary.totalBilledPkr.roundToInt())}   •   Total Paid: Rs. ${"%,d".format(summary.totalPaidPkr.roundToInt())}",
            margin + 12f,
            y + 58f,
            bodyPaint
        )

        y += 94f
        canvas.drawText(
            "CURRENT PENDING UDHAAR / BAKAYA: Rs. ${"%,d".format(summary.pendingUdhaarPkr.roundToInt())} PKR",
            margin,
            y,
            redBoldPaint
        )

        y += 22f
        canvas.drawText("Recent POS Invoices & Ledger History", margin, y, headingDark)
        y += 10f
        canvas.drawLine(margin, y, margin + contentWidth, y, borderPaint)
        y += 18f

        val dateFmt = SimpleDateFormat("dd MMM yy", Locale.getDefault())
        if (summary.matchingInvoices.isEmpty()) {
            canvas.drawText("No individual POS invoices recorded yet; opening/manual Khata balance applies.", margin, y, bodyPaint)
        } else {
            summary.matchingInvoices.take(22).forEachIndexed { idx, inv ->
                if (y > pageHeight - 60f) return@forEachIndexed
                val row = "${idx + 1}. ${inv.invoiceId}  (${dateFmt.format(Date(inv.timestamp))})  —  " +
                    "Net: Rs. ${inv.netPayablePkr.toInt()}  |  Paid: Rs. ${inv.amountPaidPkr.toInt()}  |  " +
                    "Due: Rs. ${inv.balanceDuePkr.toInt()} [${inv.paymentStatus}]"
                canvas.drawText(row.take(94), margin, y, bodyPaint)
                y += 18f
            }
        }

        doc.finishPage(page)
        return doc
    }

    fun shareKhataPdf(
        context: Context,
        summary: AdminMandiToolsEngine.CustomerKhataSummary,
        shopName: String,
        dealerPhone: String
    ) {
        val doc = buildStatementPdf(summary, shopName, dealerPhone)
        try {
            val outDir = File(context.cacheDir, "shared_invoices").apply { mkdirs() }
            val safeName = summary.customer.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24)
            val file = File(outDir, "Khata_${safeName}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { out ->
                doc.writeTo(out)
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Khata Statement for ${summary.customer.name} — Pending: Rs. ${summary.pendingUdhaarPkr.toInt()} PKR")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share Khata Statement PDF").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not share Khata PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            doc.close()
        }
    }
}
