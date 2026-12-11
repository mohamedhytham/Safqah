package com.safqah.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.Accent
import com.safqah.app.core.designsystem.LiveRed
import com.safqah.app.core.designsystem.SurfaceHighest

@Composable
fun CountdownBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    colors: List<Color> = listOf(LiveRed, Accent),
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .background(SurfaceHighest)
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(Brush.horizontalGradient(colors))
        )
    }
}
