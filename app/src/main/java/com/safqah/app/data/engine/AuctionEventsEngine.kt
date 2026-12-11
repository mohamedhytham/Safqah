package com.safqah.app.data.engine

import com.safqah.app.core.config.AppConfig
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.data.repository.FakeAuctionRepository
import com.safqah.app.data.repository.FakeBidRepository
import com.safqah.app.domain.model.AuctionStatus
import com.safqah.app.domain.model.NotificationType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * محرك الأحداث (تجريبي): بيمثّل اللي السيرفر هيبعته كـ Push/WebSocket عند الربط بـ API:
 *  - بدء وانتهاء المزادات وتسوية الفائز والخاسر.
 *  - تنبيه "ينتهي قريباً" للمزادات اللي أنا فيها.
 *  - مزايدات منافسين (وبالتالي تنبيه "تم تجاوز عطاءك").
 */
class AuctionEventsEngine(
    private val auctions: FakeAuctionRepository,
    private val bids: FakeBidRepository,
    private val notifier: AppNotifier,
    private val scope: CoroutineScope,
) {
    private val endingAlerted = mutableSetOf<String>()
    private var started = false

    fun start() {
        if (started) return
        started = true
        scope.launch {
            while (isActive) {
                delay(1_000)
                runCatching { everySecond() }
            }
        }
        if (AppConfig.SIMULATE_MARKET_ACTIVITY) {
            scope.launch {
                while (isActive) {
                    delay(AppConfig.MARKET_TICK_MS)
                    runCatching { marketTick() }
                }
            }
        }
    }

    private suspend fun everySecond() {
        val now = System.currentTimeMillis()
        val mine = bids.participatingIds()

        // 1) تنبيه قرب الانتهاء
        auctions.snapshot().forEach { a ->
            val left = a.endsAtMillis - now
            val relevant = a.id in mine || a.isMine
            if (a.status == AuctionStatus.LIVE && relevant && left in 1..AppConfig.ENDING_SOON_ALERT_MS &&
                endingAlerted.add(a.id)
            ) {
                val minutes = ((left + 59_999) / 60_000).coerceAtLeast(1)
                val tail = when {
                    a.isMine -> "السعر الحالي ${CurrencyFormatter.money(a.currentBid)}."
                    bids.isLeading(a.id) -> "أنت المتصدر حالياً بـ ${CurrencyFormatter.money(a.currentBid)}."
                    else -> "تم تجاوزك. زايد الآن قبل ما يفوتك!"
                }
                notifier.notify(
                    "مزاد ${a.title} ينتهي قريباً",
                    "باقي $minutes دقيقة تقريباً. $tail",
                    NotificationType.ENDING_SOON,
                )
            }
        }

        // 2) تغيّر الحالات + التسوية
        auctions.tick(now).forEach { change ->
            val a = change.auction
            when (change.to) {
                AuctionStatus.LIVE -> if (a.isMine) {
                    notifier.notify("بدأ مزادك", "مزاد ${a.title} أصبح جارياً الآن.", NotificationType.AUCTION)
                }
                AuctionStatus.ENDED -> {
                    if (a.isMine) {
                        val text = if (a.bidsCount > 0) "انتهى بسعر ${CurrencyFormatter.money(a.currentBid)} و${a.bidsCount} عطاء. قيّم المشتري من \"مزاداتي\"."
                        else "انتهى بدون عطاءات."
                        notifier.notify("انتهى مزادك: ${a.title}", text, NotificationType.AUCTION_RESULT)
                    }
                    bids.settle(a)?.let { r ->
                        if (r.won) {
                            notifier.notify(
                                "مبروك! فزت بالمزاد 🎉",
                                "فزت بـ ${a.title} بسعر ${CurrencyFormatter.money(r.myAmount)}. التأمين محتفظ به كدفعة مقدمة.",
                                NotificationType.AUCTION_RESULT,
                            )
                        } else {
                            notifier.notify(
                                "انتهى المزاد ولم تفز",
                                "انتهى مزاد ${a.title} بسعر ${CurrencyFormatter.money(a.currentBid)}. تم إرجاع تأمينك للرصيد المتاح.",
                                NotificationType.AUCTION_RESULT,
                            )
                        }
                    }
                }
                else -> Unit
            }
        }
    }

    private suspend fun marketTick() {
        val now = System.currentTimeMillis()
        val mine = bids.participatingIds()
        auctions.snapshot()
            .filter { it.status == AuctionStatus.LIVE && it.endsAtMillis - now > 20_000 }
            .forEach { a ->
                val chance = when {
                    a.id in mine && bids.isLeading(a.id) -> 0.4
                    a.isMine -> 0.5
                    else -> 0.12
                }
                if (Random.nextDouble() < chance) {
                    bids.competitorBid(a.id)?.let { r ->
                        if (r.outbidMe) {
                            notifier.notify(
                                "تم تجاوز عطاءك",
                                "تجاوز أحدهم عطاءك على ${a.title} إلى ${CurrencyFormatter.money(r.amount)}. زايد بـ ${CurrencyFormatter.money(r.amount + a.minIncrement)} لاستعادة الصدارة.",
                                NotificationType.OUTBID,
                            )
                        }
                    }
                }
            }
    }
}
