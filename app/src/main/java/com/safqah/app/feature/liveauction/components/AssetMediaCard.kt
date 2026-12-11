package com.safqah.app.feature.liveauction.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.safqah.app.R
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.StatusBadge
import com.safqah.app.core.i18n.Text
import com.safqah.app.domain.model.Auction

private val TabLabels = listOf("الرئيسية", "المقصورة", "المحرك", "الفحص")

@Composable
fun AssetMediaCard(
    auction: Auction,
    modifier: Modifier = Modifier,
) {
    var tab by remember(auction.id) { mutableIntStateOf(0) }
    val images = auction.gallery.ifEmpty { listOf(auction.imageUrl) }

    Box(
        modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
            .background(SurfaceHigh)
    ) {
        AsyncImage(
            model = images[tab.coerceIn(0, images.lastIndex)],
            contentDescription = auction.title,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.ph_car),
            error = painterResource(R.drawable.ph_car),
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(MediaGradientTop, Color.Transparent, MediaGradientBottom)
                )
            )
        )
        if (auction.inspectionVerified) {
            StatusBadge(
                text = "معتمد ${auction.inspectionScore}%",
                color = Success,
                icon = Icons.Filled.Verified,
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            )
        }
        Row(
            Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .clip(CircleShape)
                .background(MediaScrim)
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            androidx.compose.material3.Icon(Icons.Filled.Videocam, null, tint = OnMedia, modifier = Modifier.size(14.dp))
            Text("كاميرا 01 • بدقة 4K", style = MaterialTheme.typography.labelSmall, color = OnMedia)
        }
        if (images.size > 1) {
            Row(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MediaScrim)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                images.indices.forEach { index ->
                    val selected = index == tab
                    Surface(
                        onClick = { tab = index },
                        shape = MaterialTheme.shapes.small,
                        color = if (selected) Accent else Color.Transparent,
                        border = if (selected) null else BorderStroke(0.dp, Color.Transparent),
                    ) {
                        Text(
                            TabLabels.getOrElse(index) { "صورة ${index + 1}" },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) OnAccent else OnMedia,
                        )
                    }
                }
            }
        }
    }
}
