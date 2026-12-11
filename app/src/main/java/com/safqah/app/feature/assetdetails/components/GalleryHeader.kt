package com.safqah.app.feature.assetdetails.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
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
import com.safqah.app.core.designsystem.SurfaceHigh
import com.safqah.app.core.designsystem.components.LiveBadge
import com.safqah.app.core.i18n.Text

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GalleryHeader(
    imageUrls: List<String>,
    code: String,
    onVirtualTour: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { imageUrls.size.coerceAtLeast(1) })

    Box(modifier.fillMaxWidth().height(280.dp).background(SurfaceHigh)) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            AsyncImage(
                model = imageUrls.getOrNull(page),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.ph_villa_detail),
                error = painterResource(R.drawable.ph_villa_detail),
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(MediaGradientTop, Color.Transparent, MediaGradientBottom)
                )
            )
        )
        Row(
            Modifier.align(Alignment.TopStart).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LiveBadge(text = "مزاد حي مرتقب")
            Text(
                "أصل رقم #$code",
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MediaScrim)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = OnMedia,
            )
        }
        Row(
            Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .clip(CircleShape)
                .background(MediaScrim)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(Icons.Filled.PhotoLibrary, null, tint = OnMedia, modifier = Modifier.size(16.dp))
            Text(
                "${pagerState.currentPage + 1} / ${imageUrls.size.coerceAtLeast(1)}",
                style = MaterialTheme.typography.labelSmall,
                color = OnMedia,
            )
        }
        Surface(
            onClick = onVirtualTour,
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
            shape = CircleShape,
            color = MediaScrim,
        ) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Filled.Refresh, null, tint = OnMedia, modifier = Modifier.size(18.dp))
                Text("جولة افتراضية 360°", style = MaterialTheme.typography.labelSmall, color = OnMedia)
            }
        }
    }
}
