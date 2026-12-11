package com.safqah.app.feature.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.PaymentCard
import com.safqah.app.domain.repository.CardRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CardsViewModel(
    private val repository: CardRepository = AppModule.cardRepository,
) : ViewModel() {

    val cards: StateFlow<List<PaymentCard>> = repository.observeCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setDefault(id: String) = repository.setDefault(id)
    fun remove(id: String) = repository.remove(id)
}
