package com.safqah.app.data.repository

import com.safqah.app.domain.model.AppNotification
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.repository.NotificationRepository
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class InMemoryNotificationRepository : NotificationRepository {

    private val idGen = AtomicLong(100)
    private val now = System.currentTimeMillis()

    private val items = MutableStateFlow(
        listOf(
            AppNotification(3, "مرحباً بك في صفقة", "ابدأ المزايدة على أفخم السيارات والعقارات والمقتنيات.", now - 3_600_000, NotificationType.SYSTEM),
            AppNotification(2, "مزاد بورش 911 ينتهي قريباً", "باقي أقل من 5 دقائق على نهاية المزاد. زايد الآن!", now - 1_200_000, NotificationType.AUCTION),
            AppNotification(1, "تم تجاوز عطاءك", "تم تجاوز عطاءك على رولكس دايتونا. زايد فوراً لاستعادة الصدارة.", now - 600_000, NotificationType.BID),
        )
    )

    override fun observe(): Flow<List<AppNotification>> = items

    override fun add(title: String, body: String, type: NotificationType) {
        val n = AppNotification(idGen.incrementAndGet(), title, body, System.currentTimeMillis(), type)
        items.update { listOf(n) + it }
    }

    override fun markRead(id: Long) {
        items.update { list -> list.map { if (it.id == id) it.copy(read = true) else it } }
    }

    override fun markAllRead() {
        items.update { list -> list.map { it.copy(read = true) } }
    }
}
