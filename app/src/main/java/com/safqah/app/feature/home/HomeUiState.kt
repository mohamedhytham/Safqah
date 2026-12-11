package com.safqah.app.feature.home

import com.safqah.app.core.common.AppError
import com.safqah.app.domain.model.Auction

data class HomeUiState(
    val query: String = "",
    val filters: HomeFilters = HomeFilters(),
    val streaming: List<Auction> = emptyList(),
    val endingSoon: List<Auction> = emptyList(),
    /** نتائج البحث/الفلترة المخصصة (تظهر بدل القوائم الافتراضية). */
    val results: List<Auction> = emptyList(),
    val walletBalance: Long = 0L,
    val isLoading: Boolean = true,
    val error: AppError? = null,
) {
    /** المستخدم بيدوّر أو مفعّل فلاتر غير افتراضية. */
    val isSearching: Boolean get() = query.isNotBlank() || filters.activeCount > 0
}
