package com.safqah.app.domain.model

enum class CardBrand(val label: String) {
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    AMEX("American Express"),
    OTHER("بطاقة"),
}

/** لا نخزن رقم البطاقة الكامل ولا CVV أبداً. فقط آخر 4 أرقام. */
data class PaymentCard(
    val id: String,
    val brand: CardBrand,
    val last4: String,
    val holder: String,
    val expiry: String,
    val isDefault: Boolean,
)
