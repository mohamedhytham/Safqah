package com.safqah.app.domain.model

/** سياسة التأمين: المبلغ اللي بيتحجز من المحفظة عند أول عطاء في المزاد. */
object DepositPolicy {
    fun forStartingPrice(startingPrice: Long): Long = when {
        startingPrice >= 400_000 -> 50_000
        startingPrice >= 100_000 -> 20_000
        else -> 5_000
    }
}
