package com.safqah.app.domain.model

data class InspectionItem(val title: String, val value: String)

data class InspectionReport(
    val score: Int,
    val items: List<InspectionItem>,
    val pdfSizeMb: Double,
)
