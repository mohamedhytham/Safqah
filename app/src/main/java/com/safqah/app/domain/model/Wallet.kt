package com.safqah.app.domain.model

data class Wallet(
    val available: Long,
    val escrowHeld: Long,
    val tier: String,
    val active: Boolean,
)
