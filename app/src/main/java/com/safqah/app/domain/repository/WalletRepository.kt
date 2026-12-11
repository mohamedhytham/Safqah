package com.safqah.app.domain.repository

import com.safqah.app.domain.model.Wallet
import com.safqah.app.domain.model.WalletTransaction
import kotlinx.coroutines.flow.Flow

interface WalletRepository {
    fun observeWallet(): Flow<Wallet>
    fun observeTransactions(): Flow<List<WalletTransaction>>

    /** التأمين المحجوز لكل مزاد: auctionId -> المبلغ. */
    fun observeHolds(): Flow<Map<String, Long>>

    suspend fun deposit(amount: Long, note: String)
    suspend fun withdraw(amount: Long, note: String): Result<Unit>

    /** يحجز تأمين مزاد (مرة واحدة لكل مزاد). Result.failure(InsufficientBalance) لو الرصيد لا يكفي. */
    suspend fun hold(auctionId: String, amount: Long, note: String): Result<Unit>

    /** يفك الحجز ويرجع المبلغ للرصيد المتاح (عند تجاوز العطاء أو الخسارة). */
    suspend fun release(auctionId: String, note: String)

}
