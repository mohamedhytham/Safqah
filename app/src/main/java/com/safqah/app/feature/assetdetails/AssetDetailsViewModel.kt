package com.safqah.app.feature.assetdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.core.common.toAppError
import com.safqah.app.di.AppModule
import com.safqah.app.domain.repository.AuctionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AssetDetailsViewModel(
    private val auctionRepository: AuctionRepository = AppModule.auctionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssetDetailsUiState())
    val uiState: StateFlow<AssetDetailsUiState> = _uiState.asStateFlow()

    private var loadedId: String? = null

    fun load(id: String) {
        if (loadedId == id) return
        loadedId = id
        fetch(id)
    }

    fun retry() { loadedId?.let(::fetch) }

    private fun fetch(id: String) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            auctionRepository.getAsset(id)
                .onSuccess { asset -> _uiState.update { it.copy(asset = asset, isLoading = false, error = null) } }
                .onFailure { e -> _uiState.update { it.copy(isLoading = false, error = e.toAppError()) } }
        }
    }

    fun toggleBookmark() = _uiState.update { it.copy(bookmarked = !it.bookmarked) }
}
