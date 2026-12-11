package com.safqah.app.feature.onetapbid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.di.AppModule
import com.safqah.app.domain.repository.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class OneTapBidViewModel(
    walletRepository: WalletRepository = AppModule.walletRepository,
) : ViewModel() {

    private val oneTap = MutableStateFlow(false)

    val uiState: StateFlow<OneTapBidUiState> = combine(
        walletRepository.observeWallet(),
        oneTap,
    ) { wallet, enabled ->
        OneTapBidUiState(wallet.available, wallet.escrowHeld, enabled)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OneTapBidUiState())

    fun setOneTap(enabled: Boolean) { oneTap.value = enabled }
}
