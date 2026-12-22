package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File

object PdfManualHelper {

    private const val PDF_FILE_NAME = "Malik_Mobile_IC_App_Complete_Guide.pdf"

    fun getOrExtractPdf(context: Context): File? {
        return try {
            val dir = File(context.filesDir, "manuals").apply { mkdirs() }
            val file = File(dir, PDF_FILE_NAME)
            if (!file.exists() || file.length() < 1000) {
                context.assets.open(PDF_FILE_NAME).use { input ->
                    file.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
            file
        } catch (e: Exception) {
            android.util.Log.w("PdfManualHelper", "Failed to extract manual PDF: ${e.message}")
            null
        }
    }

    fun openOrSharePdf(context: Context) {
        val file = getOrExtractPdf(context)
        if (file == null || !file.exists()) {
            Toast.makeText(context, "User Manual PDF not found in assets", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shopName = com.example.data.repository.ScrapRepository.dealerName.value.ifBlank {
                com.example.data.repository.ScrapRepository.DEALER_NAME
            }
            val o1Name = com.example.data.repository.ScrapRepository.dealerOwner1.value
            val o1Phone = com.example.data.repository.ScrapRepository.dealerPhone1.value
            val o2Name = com.example.data.repository.ScrapRepository.dealerOwner2.value
            val o2Phone = com.example.data.repository.ScrapRepository.dealerPhone2.value
            val o3Name = com.example.data.repository.ScrapRepository.dealerOwner3.value
            val o3Phone = com.example.data.repository.ScrapRepository.dealerPhone3.value

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$shopName - Complete User Manual (PDF)")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "$shopName - Complete Features & User Manual PDF.\n" +
                    "Contacts: $o1Name ($o1Phone) / $o2Name ($o2Phone) / $o3Name ($o3Phone)"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Open / Share Complete App Manual (PDF)")
            if (context !is android.app.Activity) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
