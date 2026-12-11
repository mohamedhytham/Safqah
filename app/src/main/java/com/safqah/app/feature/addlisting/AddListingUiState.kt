package com.safqah.app.feature.addlisting

import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.PropertyType

const val MAX_PHOTOS = 10

val ListingCategories = listOf(
    AuctionCategory.REAL_ESTATE, AuctionCategory.CARS, AuctionCategory.WATCHES, AuctionCategory.JEWELRY,
)
val Conditions = listOf("جديد", "ممتاز", "جيد")

/** الأسعار هنا بالعملة المختارة في الإعدادات (ما يكتبه المستخدم). بتتحول للجنيه عند الحفظ. */
data class AddListingUiState(
    val category: AuctionCategory = AuctionCategory.REAL_ESTATE,
    val photos: List<String> = emptyList(),
    val title: String = "",
    val type: PropertyType = PropertyType.VILLA,
    val condition: String = Conditions.first(),
    val location: String = "",
    val area: String = "",
    val rooms: String = "",
    val description: String = "",
    val price: String = "",
    val increment: String = "",
    val startNow: Boolean = true,
    val startMillis: Long = 0L,
    val durationMinutes: Int = 240,
    val showErrors: Boolean = false,
    val publishing: Boolean = false,
    val publishedId: String? = null,
    val publishedCategory: AuctionCategory = AuctionCategory.REAL_ESTATE,
    val message: String? = null,
) {
    val isRealEstate: Boolean get() = category == AuctionCategory.REAL_ESTATE
    val priceValue: Long get() = price.toLongOrNull() ?: 0L
    val incrementValue: Long get() = increment.toLongOrNull() ?: 0L

    val photosValid get() = photos.isNotEmpty()
    val titleValid get() = title.trim().length >= 5
    val locationValid get() = location.trim().length >= 2
    val areaValid get() = !isRealEstate || (area.toIntOrNull() ?: 0) > 0
    val priceValid get() = priceValue > 0
    val incrementValid get() = incrementValue > 0 && incrementValue <= priceValue
    val startValid get() = startNow || startMillis > System.currentTimeMillis() + 5 * 60_000L

    val allValid get() = photosValid && titleValid && locationValid && areaValid &&
        priceValid && incrementValid && startValid
}
