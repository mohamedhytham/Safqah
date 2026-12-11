package com.safqah.app.feature.onetapbid

data class OneTapBidUiState(
    val available: Long = 0L,
    val escrow: Long = 0L,
    val oneTapEnabled: Boolean = false,
) {
    val sufficient: Boolean get() = available >= escrow
}
