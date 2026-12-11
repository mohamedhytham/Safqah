package com.safqah.app.data.repository

import com.safqah.app.core.common.AppError
import com.safqah.app.core.common.AppException
import com.safqah.app.data.FakeApi
import com.safqah.app.domain.model.*
import com.safqah.app.domain.repository.BidRepository
import com.safqah.app.domain.repository.WalletRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

/** عطاء منافس وهمي. outbidMe = كنت المتصدر واتجاوزت. */
data class CompetitorBid(val auction: Auction, val amount: Long, val outbidMe: Boolean)

/** نتيجة تسوية مزاد انتهى كنت مشارك فيه. */
data class Settlement(val auction: Auction, val won: Boolean, val myAmount: Long)

private data class MyBidRecord(val auctionId: String, val reference: String, val myAmount: Long)

/**
 * مزايدات تجريبية مترابطة مع المزادات والمحفظة:
 * عند أي عطاء ينجح: السعر الحالي + سجل العطاءات + التأمين المحجوز كلهم بيتحدثوا في نفس اللحظة.
 */
class FakeBidRepository(
    private val auctionRepo: FakeAuctionRepository,
    private val walletRepo: WalletRepository,
) : BidRepository {

    private val store = MutableStateFlow(
        FakeData.auctions.associate { it.id to FakeData.initialBids(it) }
    )

    private val records = MutableStateFlow(
        listOf(
            MyBidRecord(FakeData.LIVE_ID, "B-408", 585_000),
            MyBidRecord("3", "B-377", 90_000),
            MyBidRecord("4", "B-310", 240_000),
        )
    )
    private val refGen = AtomicInteger(500)
    private val mutex = Mutex()

    override fun observeBids(auctionId: String): Flow<List<Bid>> =
        store.map { it[auctionId].orEmpty() }.distinctUntilChanged()

    override fun observeMyBids(): Flow<List<MyBid>> =
        combine(records, auctionRepo.observeAuctions(), store) { recs, auctions, bids ->
            recs.mapNotNull { r ->
                val a = auctions.firstOrNull { it.id == r.auctionId } ?: return@mapNotNull null
                val leading = bids[a.id].orEmpty().firstOrNull()?.isMine == true
                val state = when {
                    a.status == AuctionStatus.ENDED -> if (leading) MyBidState.WON else MyBidState.LOST
                    leading -> MyBidState.WINNING
                    else -> MyBidState.OUTBID
                }
                MyBid(a, r.reference, r.myAmount, state)
            }
        }

    override suspend fun placeBid(auctionId: String, amount: Long): Result<Unit> =
        FakeApi.call(latencyMs = 250) {
            mutex.withLock {
                val auction = auctionRepo.snapshot().firstOrNull { it.id == auctionId }
                    ?: throw AppException(AppError.NotFound)
                val now = System.currentTimeMillis()
                if (auction.status != AuctionStatus.LIVE || auction.endsAtMillis <= now) {
                    throw AppException(AppError.AuctionClosed)
                }
                if (auction.isMine) throw AppException(AppError.Validation("لا يمكنك المزايدة على مزادك."))

                val bids = store.value[auctionId].orEmpty()
                val minimum = bids.firstOrNull()?.let { it.amount + auction.minIncrement } ?: auction.startingPrice
                if (amount < minimum) throw AppException(AppError.BidTooLow(minimum))

                // حجز التأمين (مرة لكل مزاد). يفشل لو الرصيد لا يكفي.
                walletRepo.hold(
                    auctionId,
                    FakeData.depositFor(auction.startingPrice),
                    "حجز تأمين على مزاد ${auction.title}",
                ).getOrElse { throw it }

                val bid = Bid(FakeData.ME_ID, amount, "الرياض", now, isLeading = true, isMine = true)
                store.update { it + (auctionId to (listOf(bid) + bids.map { b -> b.copy(isLeading = false) })) }
                auctionRepo.applyBid(auctionId, amount)
                records.update { list ->
                    if (list.any { it.auctionId == auctionId }) {
                        list.map { if (it.auctionId == auctionId) it.copy(myAmount = amount) else it }
                    } else {
                        listOf(MyBidRecord(auctionId, "B-${refGen.incrementAndGet()}", amount)) + list
                    }
                }
            }
        }

    // ---------- أدوات المحاكاة (يستخدمها AuctionEventsEngine) ----------

    fun participatingIds(): Set<String> = records.value.map { it.auctionId }.toSet()

    fun isLeading(auctionId: String): Boolean = store.value[auctionId].orEmpty().firstOrNull()?.isMine == true

    suspend fun competitorBid(auctionId: String): CompetitorBid? = mutex.withLock {
        val auction = auctionRepo.snapshot().firstOrNull { it.id == auctionId } ?: return@withLock null
        val now = System.currentTimeMillis()
        if (auction.status != AuctionStatus.LIVE || auction.endsAtMillis <= now) return@withLock null

        val bids = store.value[auctionId].orEmpty()
        val top = bids.firstOrNull()
        val wasMine = top?.isMine == true
        val amount = (top?.amount ?: auction.startingPrice) + auction.minIncrement * Random.nextInt(1, 3)
        val city = listOf("الرياض", "جدة", "الخبر", "الدمام", "دبي", "القاهرة").random()
        val bid = Bid(Random.nextInt(100, 999).toString(), amount, city, now, isLeading = true)

        store.update { it + (auctionId to (listOf(bid) + bids.map { b -> b.copy(isLeading = false) })) }
        auctionRepo.applyBid(auctionId, amount)
        if (wasMine) walletRepo.release(auctionId, "فك حجز التأمين بعد تجاوز عطائك على ${auction.title}")
        CompetitorBid(auction, amount, outbidMe = wasMine)
    }

    /** تسوية مزاد انتهى: لو ما فزتش بيرجع التأمين للرصيد المتاح. */
    suspend fun settle(auction: Auction): Settlement? = mutex.withLock {
        val record = records.value.firstOrNull { it.auctionId == auction.id } ?: return@withLock null
        val won = store.value[auction.id].orEmpty().firstOrNull()?.isMine == true
        if (!won) walletRepo.release(auction.id, "فك حجز التأمين: انتهى مزاد ${auction.title}")
        Settlement(auction, won, record.myAmount)
    }
}
