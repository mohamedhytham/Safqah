package com.safqah.app.feature.liveauction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.common.AppError
import com.safqah.app.core.common.toAppError
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.Bid
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.repository.AuctionRepository
import com.safqah.app.domain.repository.BidRepository
import com.safqah.app.domain.repository.WalletRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class LocalState(
    val selectedIncrement: Long? = null,
    val showSheet: Boolean = false,
    val submitting: Boolean = false,
    val message: String? = null,
    /** عطاء أرسلته ولسه السيرفر ما أكدش: بيظهر فوراً (تحديث متفائل). */
    val pending: Bid? = null,
)

private data class LoadState(val loading: Boolean = true, val error: AppError? = null)

@OptIn(ExperimentalCoroutinesApi::class)
class LiveAuctionViewModel(
    private val auctionRepository: AuctionRepository = AppModule.auctionRepository,
    private val bidRepository: BidRepository = AppModule.bidRepository,
    private val walletRepository: WalletRepository = AppModule.walletRepository,
    private val notifier: AppNotifier = AppModule.notifier,
) : ViewModel() {

    private val auctionId = MutableStateFlow<String?>(null)
    private val local = MutableStateFlow(LocalState())
    private val loadState = MutableStateFlow(LoadState())

    private val auctionFlow = auctionId.filterNotNull().flatMapLatest { auctionRepository.observeAuction(it) }
    private val bidsFlow = auctionId.filterNotNull().flatMapLatest { bidRepository.observeBids(it) }
    private val walletFlow = combine(walletRepository.observeWallet(), walletRepository.observeHolds()) { w, h -> w to h }
    private val metaFlow = combine(local, loadState) { l, ls -> l to ls }

    val uiState: StateFlow<LiveAuctionUiState> = combine(auctionFlow, bidsFlow, walletFlow, metaFlow) { auction, realBids, (wallet, holds), (l, load) ->
        val pending = l.pending
        // العطاء المعلّق بيظهر في السجل فوراً، وبيختفي لما العطاء الحقيقي يوصل
        val bids = if (pending != null && realBids.none { it.isMine && it.amount == pending.amount }) {
            listOf(pending) + realBids.map { it.copy(isLeading = false) }
        } else realBids

        val deposit = auction?.depositAmount ?: 0L
        val needsHold = auction != null && holds[auction.id] == null && !(auction.isMine)
        // التأمين بيتحجز عند أول عطاء: نعكسه على الرصيد لحظة الضغط
        val optimisticHold = if (pending != null && needsHold) deposit else 0L

        LiveAuctionUiState(
            auction = auction,
            bids = bids,
            currentBid = bids.firstOrNull()?.amount ?: auction?.currentBid ?: 0L,
            selectedIncrement = l.selectedIncrement ?: auction?.minIncrement ?: 0L,
            showConfirmSheet = l.showSheet,
            isSubmitting = l.submitting,
            isLoading = load.loading,
            error = load.error,
            message = l.message,
            available = wallet.available - optimisticHold,
            reserved = wallet.escrowHeld + optimisticHold,
            requiredHold = if (needsHold && pending == null) deposit else 0L,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LiveAuctionUiState())

    fun load(id: String) {
        if (auctionId.value != id) {
            local.value = LocalState()
            auctionId.value = id
            fetch(id)
        }
    }

    fun retry() { auctionId.value?.let(::fetch) }

    private fun fetch(id: String) {
        loadState.value = LoadState(loading = true)
        viewModelScope.launch {
            val r = auctionRepository.getAuction(id)
            loadState.value = LoadState(loading = false, error = r.exceptionOrNull()?.toAppError())
        }
    }

    fun selectIncrement(value: Long) = local.update { it.copy(selectedIncrement = value) }
    fun openSheet() = local.update { it.copy(showSheet = true) }
    fun dismissSheet() = local.update { it.copy(showSheet = false) }
    fun clearMessage() = local.update { it.copy(message = null) }

    fun confirmBid() {
        val id = auctionId.value ?: return
        val state = uiState.value
        if (local.value.submitting) return
        val amount = state.nextBid
        val title = state.auction?.title.orEmpty()

        // تحديث لحظي: السعر + سجل العطاءات + الرصيد المحجوز يتغيروا قبل رد السيرفر
        local.update {
            it.copy(
                submitting = true,
                showSheet = false,
                pending = Bid("", amount, "", System.currentTimeMillis(), isLeading = true, isMine = true),
            )
        }
        viewModelScope.launch {
            val result = bidRepository.placeBid(id, amount)
            if (result.isSuccess) {
                notifier.notify(
                    "تم تسجيل عطائك",
                    "عطاؤك بقيمة ${CurrencyFormatter.money(amount)} على $title",
                    NotificationType.BID,
                )
            }
            local.update {
                it.copy(
                    submitting = false,
                    pending = null,
                    message = if (result.isSuccess) "تم إرسال عطائك بنجاح"
                    else result.exceptionOrNull()?.toAppError()?.userMessage ?: "تعذر إرسال العطاء، حاول مرة أخرى",
                )
            }
        }
    }
}
