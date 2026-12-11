package com.safqah.app.domain.repository

import com.safqah.app.domain.model.Asset
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.NewListing
import kotlinx.coroutines.flow.Flow

interface AuctionRepository {
    /** يتحدث لحظياً (سعر، عدد العطاءات، حالة المزاد). */
    fun observeAuctions(): Flow<List<Auction>>
    fun observeAuction(id: String): Flow<Auction?>

    /** يجيب القائمة من الـ API. أول استدعاء بيحمّل، وبعدها تحديث. */
    suspend fun refresh(): Result<Unit>
    suspend fun getAuction(id: String): Result<Auction>
    suspend fun getAsset(id: String): Result<Asset>

    /** يضيف مزاد جديد ويرجع رقمه. */
    suspend fun addListing(listing: NewListing): Result<String>
}
