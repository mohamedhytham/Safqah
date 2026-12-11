package com.safqah.app.domain.model

data class MyBid(
    val auction: Auction,
    val reference: String,
    val myAmount: Long,
    val state: MyBidState,
)
