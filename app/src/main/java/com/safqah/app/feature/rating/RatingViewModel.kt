package com.safqah.app.feature.rating

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.common.toAppError
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.model.Rating
import com.safqah.app.domain.model.RatingRole
import com.safqah.app.domain.repository.RatingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** تقييم البائع (بعد الفوز) أو المشتري (بعد انتهاء مزادي). تستخدمه أي شاشة بـ viewModel(). */
class RatingViewModel(
    private val repository: RatingRepository = AppModule.ratingRepository,
    private val notifier: AppNotifier = AppModule.notifier,
) : ViewModel() {

    val ratings: StateFlow<Map<String, Rating>> = repository.observeMyRatings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val message = MutableStateFlow<String?>(null)
    fun clearMessage() { message.value = null }

    fun submit(auction: Auction, role: RatingRole, stars: Int, tags: List<String>, comment: String) {
        viewModelScope.launch {
            val result = repository.submit(
                Rating(auction.id, role, stars, tags, comment.trim(), System.currentTimeMillis())
            )
            if (result.isSuccess) {
                message.value = "شكراً! تم إرسال تقييمك"
                notifier.notify(
                    "تم إرسال تقييمك",
                    "قيّمت ${role.label} في ${auction.title} بـ $stars من 5.",
                    NotificationType.RATING,
                )
            } else {
                message.value = result.exceptionOrNull()?.toAppError()?.userMessage ?: "تعذر إرسال التقييم"
            }
        }
    }
}
