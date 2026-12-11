package com.safqah.app.data.repository

import com.safqah.app.core.common.AppError
import com.safqah.app.core.common.AppException
import com.safqah.app.domain.model.TransactionType
import com.safqah.app.domain.model.Wallet
import com.safqah.app.domain.model.WalletTransaction
import com.safqah.app.domain.repository.WalletRepository
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeWalletRepository : WalletRepository {

    private val idGen = AtomicLong(10)
    private val now = System.currentTimeMillis()
    private val day = 86_400_000L
    private val mutex = Mutex()

    // تأمين بورش محجوز مسبقاً (متوافق مع بيانات "مزايداتي")
    private val holds = MutableStateFlow(mapOf(FakeData.LIVE_ID to 50_000L))

    private val wallet = MutableStateFlow(
        Wallet(available = 85_500, escrowHeld = 50_000, tier = "SAFQA PRIME TIER", active = true)
    )

    private val transactions = MutableStateFlow(
        listOf(
            WalletTransaction(2, TransactionType.HOLD, "حجز تأمين على مزاد بورش 911 GT3 RS", -50_000, now - day),
            WalletTransaction(1, TransactionType.DEPOSIT, "إيداع أولي في المحفظة", 135_500, now - 5 * day),
        )
    )

    override fun observeWallet(): Flow<Wallet> = wallet.asStateFlow()

    override fun observeTransactions(): Flow<List<WalletTransaction>> = transactions.asStateFlow()

    override fun observeHolds(): Flow<Map<String, Long>> = holds.asStateFlow()

    override suspend fun deposit(amount: Long, note: String) {
        delay(300)
        mutex.withLock {
            wallet.update { it.copy(available = it.available + amount) }
            addTx(TransactionType.DEPOSIT, note, amount)
        }
    }

    override suspend fun withdraw(amount: Long, note: String): Result<Unit> {
        delay(300)
        return mutex.withLock {
            if (amount > wallet.value.available) {
                Result.failure(IllegalStateException("الرصيد غير كافٍ"))
            } else {
                wallet.update { it.copy(available = it.available - amount) }
                addTx(TransactionType.WITHDRAW, note, -amount)
                Result.success(Unit)
            }
        }
    }

    override suspend fun hold(auctionId: String, amount: Long, note: String): Result<Unit> = mutex.withLock {
        if (holds.value.containsKey(auctionId)) return@withLock Result.success(Unit)
        if (wallet.value.available < amount) {
            return@withLock Result.failure(AppException(AppError.InsufficientBalance))
        }
        wallet.update { it.copy(available = it.available - amount, escrowHeld = it.escrowHeld + amount) }
        holds.update { it + (auctionId to amount) }
        addTx(TransactionType.HOLD, note, -amount)
        Result.success(Unit)
    }

    override suspend fun release(auctionId: String, note: String) = mutex.withLock {
        val held = holds.value[auctionId] ?: return@withLock
        wallet.update { it.copy(available = it.available + held, escrowHeld = (it.escrowHeld - held).coerceAtLeast(0)) }
        holds.update { it - auctionId }
        addTx(TransactionType.REFUND, note, held)
    }

    private fun addTx(type: TransactionType, title: String, amount: Long) {
        val tx = WalletTransaction(idGen.incrementAndGet(), type, title, amount, System.currentTimeMillis())
        transactions.update { listOf(tx) + it }
    }
}
