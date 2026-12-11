package com.safqah.app.domain.repository

import com.safqah.app.domain.model.Bid
import com.safqah.app.domain.model.MyBid
import kotlinx.coroutines.flow.Flow

interface BidRepository {
    fun observeBids(auctionId: String): Flow<List<Bid>>
    fun observeMyBids(): Flow<List<MyBid>>

    /**
     * يرسل عطاء. عند النجاح: السعر الحالي + سجل العطاءات + التأمين المحجوز كلهم بيتحدثوا لحظياً.
     * عند الفشل: Result.failure(AppException(AppError...)).
     */
    suspend fun placeBid(auctionId: String, amount: Long): Result<Unit>
}
