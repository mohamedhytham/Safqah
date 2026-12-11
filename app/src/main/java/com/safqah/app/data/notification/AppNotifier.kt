package com.safqah.app.data.notification

import com.safqah.app.core.notification.NotificationHelper
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.repository.NotificationRepository
import com.safqah.app.domain.repository.SettingsRepository

/**
 * يضيف الإشعار لقائمة التطبيق دائماً، ويعرضه كإشعار نظام
 * فقط لو المستخدم مفعّل هذا النوع من الإعدادات والإذن موجود.
 */
class AppNotifier(
    private val repository: NotificationRepository,
    private val helper: NotificationHelper,
    private val settings: SettingsRepository,
) {
    fun notify(rawTitle: String, rawBody: String, type: NotificationType) {
        // الإشعار بيتخزن ويتعرض بلغة التطبيق الحالية
        val title = com.safqah.app.core.i18n.tr(rawTitle)
        val body = com.safqah.app.core.i18n.tr(rawBody)
        repository.add(title, body, type)
        val s = settings.notificationSettings.value
        val push = when (type) {
            NotificationType.BID, NotificationType.OUTBID -> s.bids
            NotificationType.WALLET -> s.wallet
            NotificationType.AUCTION, NotificationType.ENDING_SOON, NotificationType.AUCTION_RESULT -> s.auctions
            else -> true
        }
        if (push) helper.show((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), title, body)
    }
}
