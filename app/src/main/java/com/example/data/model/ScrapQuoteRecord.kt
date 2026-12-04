package com.example.data.model

data class ScrapQuoteRecord(
    val quoteId: String,
    val customerName: String,
    val city: String,
    val timestamp: Long,
    val status: String, // "Pending", "Sent to Malik", "Sold"
    val items: List<ScrapLotItem>,
    val totalNetPkr: Double,
    val notes: String = ""
)
