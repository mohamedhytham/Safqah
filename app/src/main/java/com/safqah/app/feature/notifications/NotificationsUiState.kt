package com.safqah.app.feature.notifications

import com.safqah.app.domain.model.AppNotification

data class NotificationsUiState(
    val items: List<AppNotification> = emptyList(),
) {
    val unread: Int get() = items.count { !it.read }
}
