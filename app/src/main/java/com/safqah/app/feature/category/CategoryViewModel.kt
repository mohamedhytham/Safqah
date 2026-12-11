package com.safqah.app.feature.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.common.AppError
import com.safqah.app.core.common.toAppError
import com.safqah.app.core.util.SearchMatcher
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.repository.AuctionRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class Load(val loading: Boolean = true, val error: AppError? = null)

@OptIn(FlowPreview::class)
class CategoryViewModel(
    private val auctionRepository: AuctionRepository = AppModule.auctionRepository,
    private val notifier: AppNotifier = AppModule.notifier,
) : ViewModel() {

    private val category = MutableStateFlow(AuctionCategory.ALL)
    private val status = MutableStateFlow(StatusFilter.ALL)
    private val sort = MutableStateFlow(SortOption.ENDING_SOON)
    private val reminded = MutableStateFlow<Set<String>>(emptySet())
    private val rawQuery = MutableStateFlow("")
    private val load = MutableStateFlow(Load())

    private val filterInputs = combine(category, status, sort, rawQuery.debounce(250)) { c, st, so, q ->
        listOf<Any>(c, st, so, q)
    }

    val uiState: StateFlow<CategoryUiState> = combine(
        auctionRepository.observeAuctions(), filterInputs, reminded, load, rawQuery,
    ) { auctions, inputs, rem, l, raw ->
        val cat = inputs[0] as AuctionCategory
        val st = inputs[1] as StatusFilter
        val so = inputs[2] as SortOption
        val q = inputs[3] as String

        // البحث والقسم أولاً، وعدادات الحالات بتعكس نتيجة البحث
        val scored = auctions
            .filter { cat == AuctionCategory.ALL || it.category == cat }
            .map { it to SearchMatcher.score(it, q) }
            .filter { it.second > 0 }
        val inCategory = scored.map { it.first }
        val filtered = scored.filter { st.status == null || it.first.status == st.status }

        val sorted: List<Auction> = if (q.isNotBlank()) {
            filtered.sortedByDescending { it.second }.map { it.first }
        } else {
            val items = filtered.map { it.first }
            when (so) {
                // الجارية أولاً ثم القادمة ثم المنتهية، وداخل كل مجموعة الأقرب انتهاءً
                SortOption.ENDING_SOON -> items.sortedWith(compareBy<Auction>({ it.status.ordinal }, { it.endsAtMillis }))
                SortOption.HIGHEST_BID -> items.sortedByDescending { it.currentBid }
                SortOption.MOST_BIDS -> items.sortedByDescending { it.bidsCount }
            }
        }
        CategoryUiState(
            category = cat,
            status = st,
            sort = so,
            query = raw,
            items = sorted,
            counts = StatusFilter.entries.associateWith { f ->
                inCategory.count { f.status == null || it.status == f.status }
            },
            reminded = rem,
            isLoading = l.loading,
            error = l.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoryUiState())

    init { refresh() }

    fun refresh() {
        load.value = Load(loading = true)
        viewModelScope.launch {
            val r = auctionRepository.refresh()
            load.value = Load(loading = false, error = r.exceptionOrNull()?.toAppError())
        }
    }

    fun load(value: AuctionCategory) {
        if (category.value != value) {
            category.value = value
            status.value = StatusFilter.ALL
            rawQuery.value = ""
        }
    }

    fun onQueryChange(value: String) { rawQuery.value = value }
    fun selectStatus(value: StatusFilter) { status.value = value }
    fun selectSort(value: SortOption) { sort.value = value }

    fun remind(auction: Auction) {
        if (auction.id in reminded.value) return
        reminded.update { it + auction.id }
        notifier.notify(
            "تم تفعيل التذكير",
            "سنبلغك قبل بدء مزاد ${auction.title}",
            NotificationType.AUCTION,
        )
    }
}
