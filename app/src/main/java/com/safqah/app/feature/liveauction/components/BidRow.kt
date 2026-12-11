package com.safqah.app.feature.liveauction.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.core.util.TimeFormatter
import com.safqah.app.core.util.rememberNowMillis
import com.safqah.app.domain.model.Bid
import com.safqah.app.core.i18n.Text

@Composable
fun BidRow(
    bid: Bid,
    rank: Int,
    modifier: Modifier = Modifier,
) {
    val leading = bid.isLeading
    val now by rememberNowMillis()
    Row(
        modifier
            .fillMaxWidth()
            .alpha(if (rank > 3) 0.65f else 1f)
            .clip(MaterialTheme.shapes.large)
            .background(if (leading) Accent.copy(alpha = 0.08f) else SurfaceLow)
            .border(1.dp, if (leading) Accent else OutlineSoft, MaterialTheme.shapes.large)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(if (leading) Accent.copy(alpha = 0.2f) else SurfaceHigh),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "$rank",
                style = MaterialTheme.typography.labelLarge,
                color = if (leading) AccentText else OnSurfaceMuted,
            )
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (bid.isMine) "عطاؤك" else "المزايد #${bid.bidderId}", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                if (leading) {
                    Text(
                        "المتصدر",
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .background(Accent.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentText,
                    )
                }
            }
            Text(
                listOf(TimeFormatter.formatAgoMillis((now - bid.placedAtMillis).coerceAtLeast(0)), bid.city).filter { it.isNotBlank() }.joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
            )
        }
        PriceText(
            bid.amount,
            color = if (leading) AccentText else OnSurfaceText,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
