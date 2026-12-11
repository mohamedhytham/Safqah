package com.safqah.app.feature.wallet

import com.safqah.app.domain.model.PaymentCard
import com.safqah.app.domain.model.Wallet
import com.safqah.app.domain.model.WalletTransaction

data class WalletUiState(
    val wallet: Wallet? = null,
    val transactions: List<WalletTransaction> = emptyList(),
    val cards: List<PaymentCard> = emptyList(),
    val message: String? = null,
)
