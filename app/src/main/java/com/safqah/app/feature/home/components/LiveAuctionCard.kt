package com.safqah.app.feature.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.*
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.util.rememberNowMillis
import com.safqah.app.domain.model.Auction
import com.safqah.app.core.i18n.Text

@Composable
fun LiveAuctionCard(
    auction: Auction,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now by rememberNowMillis()
    val remaining = (auction.endsAtMillis - now).coerceAtLeast(0L)
    val progress = remaining.toFloat() / auction.totalDurationMillis

    AuctionCard(
        imageUrl = auction.imageUrl,
        imageHeight = 220.dp,
        modifier = modifier,
        onClick = onJoin,
        progress = progress,
        topStart = { LiveBadge(text = "بث مباشر • ${CurrencyFormatter.number(auction.viewers.toLong())}") },
        bottomStart = { CountdownPill(remaining) },
    ) {
        Text(auction.categoryLabel, style = MaterialTheme.typography.labelSmall, color = AccentText)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Text(
                auction.title,
                style = MaterialTheme.typography.headlineSmall,
                color = OnSurfaceText,
                modifier = Modifier.weight(1f),
            )
            if (auction.inspectionVerified) {
                Spacer(Modifier.width(8.dp))
                StatusBadge("فحص معتمد", Success, icon = Icons.Filled.Verified)
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text("العطاء الحالي", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                PriceText(auction.currentBid)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("سجل التنافس", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                Text(
                    "${auction.bidsCount} عطاء",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurfaceText,
                )
            }
        }
        PrimaryBidButton(label = "انضم للمزاد الحي وضع عطاءك", onClick = onJoin)
    }
}
