package com.safqah.app.domain.model

enum class RatingRole(val label: String) {
    SELLER("البائع"),
    BUYER("المشتري"),
}

/** تقييم من المستخدم لطرف الصفقة الآخر بعد انتهاء المزاد. */
data class Rating(
    val auctionId: String,
    val role: RatingRole,        // مين اللي بيتقيّم
    val stars: Int,              // 1..5
    val tags: List<String>,
    val comment: String,
    val timeMillis: Long,
) {
    val key: String get() = "$auctionId:${role.name}"
}
