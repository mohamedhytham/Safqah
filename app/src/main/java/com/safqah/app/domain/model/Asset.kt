package com.safqah.app.domain.model

data class Asset(
    val id: String,
    val code: String,
    val title: String,
    val categoryLabel: String,
    val imageUrls: List<String>,
    val electronicDeedNo: String,
    val inspectorName: String,
    val inspectorRating: Double,
    val inspection: InspectionReport,
    val specs: List<AssetSpec>,
    val energyTitle: String,
    val energySubtitle: String,
    val startingPrice: Long,
    val minIncrement: Long,
    val depositAmount: Long,
    val startsAtMillis: Long,
    val startsAtLabel: String,
)
