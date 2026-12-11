package com.safqah.app.domain.repository

import com.safqah.app.domain.model.CardBrand
import com.safqah.app.domain.model.PaymentCard
import kotlinx.coroutines.flow.Flow

interface CardRepository {
    fun observeCards(): Flow<List<PaymentCard>>
    fun addCard(brand: CardBrand, last4: String, holder: String, expiry: String)
    fun remove(id: String)
    fun setDefault(id: String)
}
