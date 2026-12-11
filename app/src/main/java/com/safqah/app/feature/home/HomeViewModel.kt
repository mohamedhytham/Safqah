package com.safqah.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.common.AppError
import com.safqah.app.core.common.toAppError
import com.safqah.app.core.util.SearchMatcher
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.AuctionStatus
import com.safqah.app.domain.repository.AuctionRepository
import com.safqah.app.domain.repository.WalletRepository
import com.safqah.app.feature.category.SortOption
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class LoadState(val loading: Boolean = true, val error: AppError? = null)

@OptIn(FlowPreview::class)
class HomeViewModel(
    private val auctionRepository: AuctionRepository = AppModule.auctionRepository,
    walletRepository: WalletRepository = AppModule.walletRepository,
) : ViewModel() {

    /** النص اللي بيكتبه المستخدم (فوري للحقل). */
    private val rawQuery = MutableStateFlow("")
    private val filters = MutableStateFlow(HomeFilters())
    private val load = MutableStateFlow(LoadState())

    /** النص المستخدم فعلياً في البحث بعد انتظار 250ms من آخر حرف. */
    private val query = rawQuery.debounce(250)

    val uiState: StateFlow<HomeUiState> = combine(
        auctionRepository.observeAuctions(),
        walletRepository.observeWallet(),
        query,
        filters,
        combine(load, rawQuery) { l, raw -> l to raw },
    ) { auctions, wallet, q, f, (l, raw) ->
        val matched = auctions
            .asSequence()
            .filter { f.category == AuctionCategory.ALL || it.category == f.category }
            .filter { f.status.status == null || it.status == f.status.status }
            .filter { f.priceRange.matches(it.currentBid) }
            .filter { !f.onlyVerified || it.inspectionVerified }
            .filter { !f.onlyStreaming || it.isStreaming }
            .map { it to SearchMatcher.score(it, q) }
            .filter { it.second > 0 }
            .toList()

        val searching = q.isNotBlank() || f.activeCount > 0
        val results = if (q.isNotBlank()) {
            // الأقرب صلة أولاً، وعند التعادل حسب الترتيب المختار
            matched.sortedWith(
                compareByDescending<Pair<Auction, Int>> { it.second }.thenComparator { a, b -> compareBySort(f.sort, a.first, b.first) }
            ).map { it.first }
        } else {
            matched.map { it.first }.sortedWith(f.sort)
        }

        // القوائم الافتراضية: الجارية فقط
        val live = auctions.filter { it.status == AuctionStatus.LIVE }
        HomeUiState(
            query = raw,
            filters = f,
            streaming = if (searching) emptyList() else live.filter { it.isStreaming }.sortedWith(f.sort),
            endingSoon = if (searching) emptyList() else live.filter { !it.isStreaming }.sortedWith(f.sort),
            results = if (searching) results else emptyList(),
            walletBalance = wallet.available,
            isLoading = l.loading,
            error = l.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    init { refresh() }

    fun refresh() {
        load.value = LoadState(loading = true)
        viewModelScope.launch {
            val r = auctionRepository.refresh()
            load.value = LoadState(loading = false, error = r.exceptionOrNull()?.toAppError())
        }
    }

    private fun List<Auction>.sortedWith(sort: SortOption): List<Auction> = when (sort) {
        SortOption.ENDING_SOON -> sortedBy { it.endsAtMillis }
        SortOption.HIGHEST_BID -> sortedByDescending { it.currentBid }
        SortOption.MOST_BIDS -> sortedByDescending { it.bidsCount }
    }

    private fun compareBySort(sort: SortOption, a: Auction, b: Auction): Int = when (sort) {
        SortOption.ENDING_SOON -> a.endsAtMillis.compareTo(b.endsAtMillis)
        SortOption.HIGHEST_BID -> b.currentBid.compareTo(a.currentBid)
        SortOption.MOST_BIDS -> b.bidsCount.compareTo(a.bidsCount)
    }

    fun onQueryChange(value: String) { rawQuery.value = value }
    fun onCategorySelected(value: AuctionCategory) = filters.update { it.copy(category = value) }
    fun applyFilters(value: HomeFilters) { filters.value = value }
    fun resetFilters() { filters.value = HomeFilters() }
    fun clearSearch() { rawQuery.value = ""; filters.value = HomeFilters() }
}
