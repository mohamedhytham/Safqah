package com.safqah.app.domain.model

enum class ThemeMode(val label: String) {
    SYSTEM("تلقائي (حسب إعداد الجهاز)"),
    LIGHT("فاتح"),
    DARK("داكن"),
}

data class NotificationSettings(
    val bids: Boolean = true,
    val wallet: Boolean = true,
    val auctions: Boolean = true,
)
