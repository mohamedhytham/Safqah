package com.safqah.app.feature.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.model.PaymentCard
import com.safqah.app.domain.repository.CardRepository
import com.safqah.app.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WalletViewModel(
    private val walletRepository: WalletRepository = AppModule.walletRepository,
    cardRepository: CardRepository = AppModule.cardRepository,
    private val notifier: AppNotifier = AppModule.notifier,
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<WalletUiState> = combine(
        walletRepository.observeWallet(),
        walletRepository.observeTransactions(),
        cardRepository.observeCards(),
        message,
    ) { wallet, transactions, cards, msg ->
        WalletUiState(wallet, transactions, cards, msg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WalletUiState())

    fun clearMessage() { message.value = null }

    /** تجريبي: يزيد الرصيد داخل التطبيق فقط ولا يخصم من البطاقة. */
    fun deposit(amount: Long, card: PaymentCard) {
        viewModelScope.launch {
            walletRepository.deposit(amount, "إيداع من ${card.brand.label} •••• ${card.last4}")
            val text = "تم إيداع ${CurrencyFormatter.money(amount)} من ${card.brand.label} •••• ${card.last4}"
            message.value = text
            notifier.notify("تم الإيداع", text, NotificationType.WALLET)
        }
    }

    fun withdraw(amount: Long, card: PaymentCard) {
        viewModelScope.launch {
            val result = walletRepository.withdraw(amount, "سحب إلى ${card.brand.label} •••• ${card.last4}")
            if (result.isSuccess) {
                val text = "تم سحب ${CurrencyFormatter.money(amount)} إلى ${card.brand.label} •••• ${card.last4}"
                message.value = text
                notifier.notify("تم السحب", text, NotificationType.WALLET)
            } else {
                message.value = "الرصيد غير كافٍ للسحب"
            }
        }
    }
}
