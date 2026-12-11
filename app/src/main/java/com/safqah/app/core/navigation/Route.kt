package com.safqah.app.core.navigation

import com.safqah.app.domain.model.AuctionCategory

sealed class Route(val path: String) {
    data object Home : Route("home")
    data object MyBids : Route("my_bids")
    data object Wallet : Route("wallet")
    data object Settings : Route("settings")
    data object Notifications : Route("notifications")
    data object Cards : Route("cards")
    data object AddCard : Route("add_card")
    data object MyListings : Route("my_listings")
    data object AddListing : Route("add_listing?category={category}") {
        const val BASE = "add_listing"
        const val ARG = "category"
        fun create(category: AuctionCategory) = "add_listing?category=${category.name}"
    }
    data object Category : Route("category/{category}") {
        const val ARG = "category"
        fun create(category: AuctionCategory) = "category/${category.name}"
    }
    data object LiveAuction : Route("auction/{auctionId}") {
        const val ARG = "auctionId"
        fun create(id: String) = "auction/$id"
    }
    data object AssetDetails : Route("asset/{assetId}") {
        const val ARG = "assetId"
        fun create(id: String) = "asset/$id"
    }
}
