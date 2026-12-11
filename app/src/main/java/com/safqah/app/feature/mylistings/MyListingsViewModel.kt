package com.safqah.app.feature.mylistings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.common.AppError
import com.safqah.app.core.common.toAppError
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.Rating
import com.safqah.app.domain.repository.AuctionRepository
import com.safqah.app.domain.repository.RatingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MyListingsUiState(
    val items: List<Auction> = emptyList(),
    val ratings: Map<String, Rating> = emptyMap(),
    val isLoading: Boolean = true,
    val error: AppError? = null,
)

class MyListingsViewModel(
    private val auctionRepository: AuctionRepository = AppModule.auctionRepository,
    ratingRepository: RatingRepository = AppModule.ratingRepository,
) : ViewModel() {

    private val load = MutableStateFlow<Pair<Boolean, AppError?>>(true to null)

    val uiState: StateFlow<MyListingsUiState> = combine(
        auctionRepository.observeAuctions(), ratingRepository.observeMyRatings(), load,
    ) { auctions, ratings, (loading, error) ->
        MyListingsUiState(
            items = auctions.filter { it.isMine },
            ratings = ratings,
            isLoading = loading,
            error = error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyListingsUiState())

    init { refresh() }

    fun refresh() {
        load.value = true to null
        viewModelScope.launch {
            load.value = false to auctionRepository.refresh().exceptionOrNull()?.toAppError()
        }
    }
}
