package com.safqah.app.feature.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class NotificationsViewModel(
    private val repository: NotificationRepository = AppModule.notificationRepository,
    private val notifier: AppNotifier = AppModule.notifier,
) : ViewModel() {

    val uiState: StateFlow<NotificationsUiState> = repository.observe()
        .map { NotificationsUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotificationsUiState())

    fun markRead(id: Long) = repository.markRead(id)
    fun markAllRead() = repository.markAllRead()

    fun sendTest() {
        notifier.notify("إشعار تجريبي", "الإشعارات شغالة بنجاح على جهازك ✅", NotificationType.SYSTEM)
    }
}
