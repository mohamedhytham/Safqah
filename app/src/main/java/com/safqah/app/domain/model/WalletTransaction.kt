package com.safqah.app.domain.model

enum class TransactionType { DEPOSIT, WITHDRAW, HOLD, REFUND }

/** amount موجب = دخل للمحفظة، سالب = خرج منها. */
data class WalletTransaction(
    val id: Long,
    val type: TransactionType,
    val title: String,
    val amount: Long,
    val timeMillis: Long,
)
