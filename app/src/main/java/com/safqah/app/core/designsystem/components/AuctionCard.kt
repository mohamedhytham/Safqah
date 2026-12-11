package com.safqah.app.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.safqah.app.R
import com.safqah.app.core.designsystem.MediaGradientBottom
import com.safqah.app.core.designsystem.MediaGradientTop
import com.safqah.app.core.designsystem.OutlineSoft
import com.safqah.app.core.designsystem.SurfaceHigh
import com.safqah.app.core.designsystem.SurfaceLow

/** كارت مزاد: صورة بالأعلى + 4 أماكن للشارات فوق الصورة + محتوى تحتها. */
@Composable
fun AuctionCard(
    imageUrl: String,
    modifier: Modifier = Modifier,
    imageHeight: Dp = 200.dp,
    onClick: (() -> Unit)? = null,
    progress: Float? = null,
    topStart: (@Composable () -> Unit)? = null,
    topEnd: (@Composable () -> Unit)? = null,
    bottomStart: (@Composable () -> Unit)? = null,
    bottomEnd: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Surface(
        modifier = modifier.fillMaxWidth().then(clickModifier),
        shape = MaterialTheme.shapes.large,
        color = SurfaceLow,
        border = BorderStroke(1.dp, OutlineSoft),
    ) {
        Column {
            Box(Modifier.fillMaxWidth().height(imageHeight)) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.ph_showroom),
                    error = painterResource(R.drawable.ph_showroom),
                    modifier = Modifier.fillMaxSize().background(SurfaceHigh),
                )
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MediaGradientTop,
                                    Color.Transparent,
                                    MediaGradientBottom,
                                )
                            )
                        )
                )
                if (topStart != null) Box(Modifier.align(Alignment.TopStart).padding(12.dp)) { topStart() }
                if (topEnd != null) Box(Modifier.align(Alignment.TopEnd).padding(12.dp)) { topEnd() }
                if (bottomStart != null) Box(Modifier.align(Alignment.BottomStart).padding(12.dp)) { bottomStart() }
                if (bottomEnd != null) Box(Modifier.align(Alignment.BottomEnd).padding(12.dp)) { bottomEnd() }
            }
            if (progress != null) CountdownBar(progress)
            Column(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}
