package com.safqah.app.feature.category

import com.safqah.app.core.common.AppError
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.AuctionStatus

enum class StatusFilter(val label: String, val status: AuctionStatus?) {
    ALL("الكل", null),
    LIVE("جارية", AuctionStatus.LIVE),
    UPCOMING("قريباً", AuctionStatus.UPCOMING),
    ENDED("منتهية", AuctionStatus.ENDED),
}

enum class SortOption(val label: String) {
    ENDING_SOON("الأقرب انتهاءً"),
    HIGHEST_BID("الأعلى سعراً"),
    MOST_BIDS("الأكثر مزايدة"),
}

data class CategoryUiState(
    val category: AuctionCategory = AuctionCategory.ALL,
    val status: StatusFilter = StatusFilter.ALL,
    val sort: SortOption = SortOption.ENDING_SOON,
    val query: String = "",
    val items: List<Auction> = emptyList(),
    val counts: Map<StatusFilter, Int> = emptyMap(),
    val reminded: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val error: AppError? = null,
)
