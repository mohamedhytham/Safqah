package com.safqah.app.core.qr

import android.net.Uri
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionCategory

/** روابط QR: safqah://auction/{id} للمزادات و safqah://asset/{id} للعقارات. */
object QrLinks {
    const val SCHEME = "safqah"

    sealed interface Target {
        data class LiveAuction(val id: String) : Target
        data class Asset(val id: String) : Target
    }

    fun forAuction(auction: Auction): String =
        if (auction.category == AuctionCategory.REAL_ESTATE) forAsset(auction.id) else "$SCHEME://auction/${auction.id}"

    fun forAsset(id: String): String = "$SCHEME://asset/$id"

    /** يقرأ محتوى QR ويرجع وجهة التطبيق أو null لو مش من صفقة. */
    fun parse(raw: String?): Target? {
        if (raw.isNullOrBlank()) return null
        val uri = runCatching { Uri.parse(raw.trim()) }.getOrNull() ?: return null
        if (uri.scheme != SCHEME) return null
        val id = uri.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() } ?: return null
        return when (uri.host) {
            "auction" -> Target.LiveAuction(id)
            "asset" -> Target.Asset(id)
            else -> null
        }
    }
}
