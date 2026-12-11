package com.safqah.app.feature.liveauction.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.CountdownBar
import com.safqah.app.core.designsystem.components.CountdownText
import com.safqah.app.core.designsystem.components.LiveBadge
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.domain.model.Auction
import com.safqah.app.core.i18n.Text

@Composable
fun LiveHeader(
    auction: Auction,
    remainingMillis: Long,
    progress: Float,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .background(SurfaceLow)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(SurfaceHigh),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = OnSurfaceText)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        "مزاد نخبوي مباشر • رقم #${auction.id}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentText,
                    )
                    Text(
                        auction.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurfaceText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LiveBadge(text = "مباشر")
                Row(
                    Modifier.clip(CircleShape).background(SurfaceHigh).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Filled.Visibility, null, tint = OnSurfaceMuted, modifier = Modifier.size(14.dp))
                    Text(
                        CurrencyFormatter.number(auction.viewers.toLong()),
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.Timer, null, tint = LiveRed, modifier = Modifier.size(18.dp))
                Text("الوقت الحاسم المتبقي", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            }
            CountdownText(remainingMillis)
        }
        Spacer(Modifier.height(6.dp))
        CountdownBar(progress = progress, height = 6.dp)
    }
}
