package com.safqah.app.domain.repository

import com.safqah.app.domain.model.AppNotification
import com.safqah.app.domain.model.NotificationType
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun observe(): Flow<List<AppNotification>>
    fun add(title: String, body: String, type: NotificationType)
    fun markRead(id: Long)
    fun markAllRead()
}
