package com.safqah.app.domain.model

data class Bid(
    val bidderId: String,
    val amount: Long,
    val city: String,
    val placedAtMillis: Long,
    val isLeading: Boolean,
    /** العطاء بتاعي أنا. */
    val isMine: Boolean = false,
)
