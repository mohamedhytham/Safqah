package com.safqah.app.domain.model

enum class NotificationType { BID, OUTBID, WALLET, AUCTION, ENDING_SOON, AUCTION_RESULT, RATING, ACCOUNT, SYSTEM }

data class AppNotification(
    val id: Long,
    val title: String,
    val body: String,
    val timeMillis: Long,
    val type: NotificationType,
    val read: Boolean = false,
)
