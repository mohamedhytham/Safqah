package com.safqah.app.feature.liveauction.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.domain.model.Auction
import com.safqah.app.feature.rating.StarsRow
import java.util.Locale
import com.safqah.app.core.i18n.Text

/** بطاقة البائع: الاسم + متوسط التقييم وعدد المقيّمين. */
@Composable
fun SellerCard(auction: Auction, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(AccentContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(auction.sellerName.take(1), style = MaterialTheme.typography.titleMedium, color = OnAccentContainer)
        }
        Column(Modifier.weight(1f)) {
            Text("البائع", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            Text(auction.sellerName, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
        }
        if (auction.sellerReviews > 0) {
            Column(horizontalAlignment = Alignment.End) {
                StarsRow(auction.sellerRating)
                Text(
                    "${String.format(Locale.US, "%.1f", auction.sellerRating)} (${auction.sellerReviews} تقييم)",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                )
            }
        } else {
            Text("بائع جديد", style = MaterialTheme.typography.labelSmall, color = AccentText)
        }
    }
}
