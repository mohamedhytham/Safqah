package com.safqah.app.feature.category.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.*
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.util.rememberNowMillis
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionStatus
import com.safqah.app.core.i18n.Text

/** كارت مزاد داخل صفحة القسم. شكله يتغير حسب الحالة: جارٍ / قريباً / منتهٍ. */
@Composable
fun CategoryAuctionCard(
    auction: Auction,
    reminded: Boolean,
    onClick: () -> Unit,
    onRemind: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (auction.status) {
        AuctionStatus.LIVE -> LiveCard(auction, onClick, modifier)
        AuctionStatus.UPCOMING -> UpcomingCard(auction, reminded, onClick, onRemind, modifier)
        AuctionStatus.ENDED -> EndedCard(auction, onClick, modifier)
    }
}

@Composable
private fun LiveCard(auction: Auction, onClick: () -> Unit, modifier: Modifier) {
    val now by rememberNowMillis()
    val remaining = (auction.endsAtMillis - now).coerceAtLeast(0L)
    AuctionCard(
        imageUrl = auction.imageUrl,
        imageHeight = 190.dp,
        modifier = modifier,
        onClick = onClick,
        progress = remaining.toFloat() / auction.totalDurationMillis,
        topStart = {
            LiveBadge(
                text = if (auction.isStreaming) "بث مباشر • ${CurrencyFormatter.number(auction.viewers.toLong())}"
                else "مباشر الآن"
            )
        },
        bottomStart = { CountdownPill(remaining) },
    ) {
        Text(auction.categoryLabel, style = MaterialTheme.typography.labelSmall, color = AccentText)
        Text(auction.title, style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text("العطاء الحالي", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                PriceText(auction.currentBid)
            }
            Text("${auction.bidsCount} عطاء", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
        }
        PrimaryBidButton(label = "ادخل المزاد وزايد", onClick = onClick)
    }
}

@Composable
private fun UpcomingCard(
    auction: Auction,
    reminded: Boolean,
    onClick: () -> Unit,
    onRemind: () -> Unit,
    modifier: Modifier,
) {
    val now by rememberNowMillis()
    val startsIn = (auction.startsAtMillis - now).coerceAtLeast(0L)
    AuctionCard(
        imageUrl = auction.imageUrl,
        imageHeight = 190.dp,
        modifier = modifier,
        onClick = onClick,
        topStart = { StatusBadge("قريباً", OnMedia, icon = Icons.Filled.Schedule) },
        bottomStart = { CountdownPill(startsIn, label = "يبدأ بعد") },
    ) {
        Text(auction.categoryLabel, style = MaterialTheme.typography.labelSmall, color = AccentText)
        Text(auction.title, style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
        Column {
            Text("السعر الافتتاحي", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            PriceText(auction.startingPrice, color = OnSurfaceText)
        }
        if (reminded) {
            OutlinedButton(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Icon(Icons.Filled.CheckCircle, null, tint = Success, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("تم تفعيل التذكير", style = MaterialTheme.typography.labelLarge, color = Success)
            }
        } else {
            Button(
                onClick = onRemind,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
            ) {
                Icon(Icons.Filled.Notifications, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("ذكّرني قبل البدء", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun EndedCard(auction: Auction, onClick: () -> Unit, modifier: Modifier) {
    AuctionCard(
        imageUrl = auction.imageUrl,
        imageHeight = 160.dp,
        modifier = modifier,
        onClick = onClick,
        topStart = { StatusBadge("انتهى المزاد", OnMedia) },
    ) {
        Text(auction.categoryLabel, style = MaterialTheme.typography.labelSmall, color = AccentText)
        Text(auction.title, style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text("الترسية النهائية", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                PriceText(auction.currentBid, color = OnSurfaceText)
            }
            Text("${auction.bidsCount} عطاء", style = MaterialTheme.typography.labelLarge, color = OnSurfaceMuted)
        }
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, OutlineSoft),
        ) { Text("عرض التفاصيل", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText) }
    }
}
