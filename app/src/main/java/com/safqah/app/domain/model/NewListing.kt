package com.safqah.app.domain.model

/** بيانات مزاد جديد يضيفه المستخدم (أي قسم). */
data class NewListing(
    val category: AuctionCategory,
    val title: String,
    val propertyType: PropertyType?,   // للعقارات فقط
    val condition: String?,            // لغير العقارات: جديد / ممتاز / جيد
    val location: String,
    val areaSqm: Int,                  // للعقارات فقط (0 غير ذلك)
    val rooms: Int,
    val description: String,
    val startingPrice: Long,
    val minIncrement: Long,
    val startsAtMillis: Long,          // <= الآن يعني يبدأ فوراً
    val durationMillis: Long,
    val photoUris: List<String>,
)
