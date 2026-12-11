package com.safqah.app.feature.home

import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.feature.category.StatusFilter
import com.safqah.app.feature.category.SortOption

enum class PriceRange(val label: String, val min: Long, val max: Long) {
    ANY("أي سعر", 0, Long.MAX_VALUE),
    UNDER_100K("أقل من 100 ألف", 0, 100_000),
    MID("100 ألف – مليون", 100_000, 1_000_000),
    HIGH("1 – 10 مليون", 1_000_000, 10_000_000),
    PREMIUM("أكثر من 10 مليون", 10_000_000, Long.MAX_VALUE);

    fun matches(value: Long): Boolean = value >= min && value < max || (this == ANY)
}

data class HomeFilters(
    val category: AuctionCategory = AuctionCategory.ALL,
    val priceRange: PriceRange = PriceRange.ANY,
    val onlyVerified: Boolean = false,
    val onlyStreaming: Boolean = false,
    val status: StatusFilter = StatusFilter.ALL,
    val sort: SortOption = SortOption.ENDING_SOON,
) {
    val activeCount: Int
        get() = listOf(
            category != AuctionCategory.ALL,
            priceRange != PriceRange.ANY,
            onlyVerified,
            onlyStreaming,
            status != StatusFilter.ALL,
            sort != SortOption.ENDING_SOON,
        ).count { it }
}
