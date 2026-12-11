package com.safqah.app.feature.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.AuctionCard
import com.safqah.app.core.designsystem.components.CountdownPill
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.core.designsystem.components.StatusBadge
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.util.rememberNowMillis
import com.safqah.app.domain.model.Auction
import com.safqah.app.core.i18n.Text

@Composable
fun EndingSoonCard(
    auction: Auction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val now by rememberNowMillis()
    val remaining = (auction.endsAtMillis - now).coerceAtLeast(0L)
    val locationBadge: (@Composable () -> Unit)? = auction.location?.let { place ->
        @Composable { StatusBadge(place, OnMedia, icon = Icons.Filled.Place) }
    }

    AuctionCard(
        imageUrl = auction.imageUrl,
        imageHeight = 200.dp,
        modifier = modifier,
        onClick = onClick,
        topStart = locationBadge,
        bottomStart = { CountdownPill(remaining, label = "متبقي:") },
    ) {
        Text(auction.categoryLabel, style = MaterialTheme.typography.labelSmall, color = AccentText)
        Text(auction.title, style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
        HorizontalDivider(color = OutlineSoft)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column {
                Text("أعلى عطاء حالي", style = MaterialTheme.typography.labelSmall, color = AccentText)
                PriceText(auction.currentBid)
                Text("${auction.bidsCount} عطاء", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("السعر الافتتاحي", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                Text(
                    CurrencyFormatter.sar(auction.startingPrice),
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceMuted,
                )
            }
        }
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, OutlineSoft),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceHigh, contentColor = OnSurfaceText),
        ) {
            Icon(Icons.Filled.Add, null, tint = AccentText, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "تقديم عطاء سريع (${CurrencyFormatter.signed(auction.minIncrement)})",
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
