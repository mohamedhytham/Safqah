package com.safqah.app.feature.liveauction

import com.safqah.app.core.common.AppError
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.Bid

data class LiveAuctionUiState(
    val auction: Auction? = null,
    val bids: List<Bid> = emptyList(),
    val currentBid: Long = 0L,
    val selectedIncrement: Long = 0L,
    val showConfirmSheet: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoading: Boolean = true,
    val error: AppError? = null,
    val message: String? = null,
    /** رصيد المحفظة كما يظهر الآن (بعد خصم التأمين المتوقع للعطاء المعلّق). */
    val available: Long = 0L,
    /** التأمين المحجوز كله، بما فيه تأمين هذا المزاد لحظة الضغط. */
    val reserved: Long = 0L,
    /** تأمين هذا المزاد اللي لسه هيتحجز (0 لو متحجز قبل كده). */
    val requiredHold: Long = 0L,
) {
    /** الأدنى / الموصى / الحاسم = x1 / x2 / x4 من الحد الأدنى للزيادة */
    val increments: List<Long>
        get() = auction?.minIncrement?.let { listOf(it, it * 2, it * 4) }.orEmpty()

    val nextBid: Long
        get() = currentBid + selectedIncrement

    val iAmLeading: Boolean get() = bids.firstOrNull()?.isMine == true
    val insufficientBalance: Boolean get() = requiredHold > available
}
