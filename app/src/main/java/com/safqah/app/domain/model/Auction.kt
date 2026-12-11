package com.safqah.app.domain.model

data class Auction(
    val id: String,
    val title: String,
    val categoryLabel: String,
    val category: AuctionCategory,
    val imageUrl: String,
    val gallery: List<String> = listOf(imageUrl),
    val status: AuctionStatus,
    val currentBid: Long,
    val startingPrice: Long,
    val minIncrement: Long,
    val bidsCount: Int,
    val viewers: Int,
    val startsAtMillis: Long = 0L,
    val endsAtMillis: Long,
    val totalDurationMillis: Long,
    val inspectionVerified: Boolean,
    val inspectionScore: Int = 0,
    val isStreaming: Boolean = false,
    val location: String? = null,
    val sellerName: String = "صفقة • بائع موثّق",
    val sellerRating: Double = 4.8,
    val sellerReviews: Int = 120,
    /** المزاد أنشأته أنا (أنا البائع). */
    val isMine: Boolean = false,
) {
    /** التأمين المطلوب لأول عطاء. */
    val depositAmount: Long get() = DepositPolicy.forStartingPrice(startingPrice)
}
