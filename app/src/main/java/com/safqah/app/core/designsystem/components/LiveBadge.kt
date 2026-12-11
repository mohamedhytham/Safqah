package com.safqah.app.core.designsystem.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.LiveRed
import com.safqah.app.core.designsystem.OnMedia
import com.safqah.app.core.designsystem.MediaScrim
import com.safqah.app.core.i18n.Text

@Composable
fun LiveBadge(
    modifier: Modifier = Modifier,
    text: String = "مباشر الآن",
) {
    val transition = rememberInfiniteTransition(label = "live")
    val dotAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "dot",
    )
    Row(
        modifier
            .clip(CircleShape)
            .background(MediaScrim)
            .border(1.dp, LiveRed.copy(alpha = 0.6f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(8.dp)
                .alpha(dotAlpha)
                .background(LiveRed, CircleShape)
        )
        Text(
            text,
            style = MaterialTheme.typography.labelSmall,
            color = OnMedia,
        )
    }
}
