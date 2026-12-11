package com.safqah.app.feature.mybids

import com.safqah.app.domain.model.MyBid
import com.safqah.app.domain.model.MyBidState
import com.safqah.app.domain.model.PaymentCard
import com.safqah.app.domain.model.Rating
import com.safqah.app.domain.model.Wallet

enum class MyBidsTab(val label: String, val states: Set<MyBidState>) {
    ACTIVE("مزادات نشطة", setOf(MyBidState.WINNING, MyBidState.OUTBID)),
    WON("صفقات رابحة", setOf(MyBidState.WON)),
    PAST("لم أفز بها", setOf(MyBidState.LOST)),
}

data class MyBidsUiState(
    val wallet: Wallet? = null,
    val tab: MyBidsTab = MyBidsTab.ACTIVE,
    val bids: List<MyBid> = emptyList(),
    val activeCount: Int = 0,
    val wonCount: Int = 0,
    val pastCount: Int = 0,
    val ratings: Map<String, Rating> = emptyMap(),
    val cards: List<PaymentCard> = emptyList(),
    val message: String? = null,
)
