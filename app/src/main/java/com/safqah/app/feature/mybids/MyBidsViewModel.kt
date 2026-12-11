package com.safqah.app.feature.mybids

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.MyBidState
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.model.PaymentCard
import com.safqah.app.domain.repository.BidRepository
import com.safqah.app.domain.repository.CardRepository
import com.safqah.app.domain.repository.RatingRepository
import com.safqah.app.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MyBidsViewModel(
    bidRepository: BidRepository = AppModule.bidRepository,
    private val walletRepository: WalletRepository = AppModule.walletRepository,
    cardRepository: CardRepository = AppModule.cardRepository,
    ratingRepository: RatingRepository = AppModule.ratingRepository,
    private val notifier: AppNotifier = AppModule.notifier,
) : ViewModel() {

    private val tab = MutableStateFlow(MyBidsTab.ACTIVE)
    private val message = MutableStateFlow<String?>(null)

    private val extras = combine(cardRepository.observeCards(), ratingRepository.observeMyRatings()) { c, r -> c to r }

    val uiState: StateFlow<MyBidsUiState> = combine(
        walletRepository.observeWallet(),
        bidRepository.observeMyBids(),
        tab,
        message,
        extras,
    ) { wallet, bids, selectedTab, msg, (cards, ratings) ->
        MyBidsUiState(
            wallet = wallet,
            tab = selectedTab,
            bids = bids.filter { it.state in selectedTab.states },
            activeCount = bids.count { it.state == MyBidState.WINNING || it.state == MyBidState.OUTBID },
            wonCount = bids.count { it.state == MyBidState.WON },
            pastCount = bids.count { it.state == MyBidState.LOST },
            ratings = ratings,
            cards = cards,
            message = msg,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyBidsUiState())

    fun selectTab(value: MyBidsTab) { tab.value = value }
    fun showMessage(text: String) { message.value = text }
    fun clearMessage() { message.value = null }

    /** إيداع تجريبي: يزيد الرصيد داخل التطبيق فقط ولا يخصم من البطاقة فعلياً. */
    fun deposit(amount: Long, card: PaymentCard) {
        viewModelScope.launch {
            walletRepository.deposit(amount, "إيداع من ${card.brand.label} •••• ${card.last4}")
            val text = "تم إيداع ${CurrencyFormatter.money(amount)} من ${card.brand.label} •••• ${card.last4}"
            message.value = text
            notifier.notify("تم الإيداع", text, NotificationType.WALLET)
        }
    }
}
