package com.safqah.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.LiveRed
import com.safqah.app.core.util.TimeFormatter
import com.safqah.app.core.designsystem.UrgentOnMedia
import com.safqah.app.core.designsystem.OnMedia
import com.safqah.app.core.designsystem.MediaScrim
import com.safqah.app.core.i18n.Text

@Composable
fun CountdownText(
    remainingMillis: Long,
    modifier: Modifier = Modifier,
    color: Color = LiveRed,
    style: TextStyle = MaterialTheme.typography.labelMedium,
) {
    val days = TimeFormatter.daysPart(remainingMillis)
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        // "1 يوم" بالعربي، وبعدها العداد HH:MM:SS
        if (days > 0) {
            Text(
                text = if (com.safqah.app.core.i18n.I18n.isArabic) {
                    if (days == 1L) "يوم" else if (days == 2L) "يومان" else "$days أيام"
                } else "${days}d",
                color = color,
                style = style,
            )
        }
        // الأرقام لازم تفضل LTR عشان 00:03:22 ما تتعكسش
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = TimeFormatter.hmsAfterDays(remainingMillis),
                color = color,
                style = style.copy(fontFeatureSettings = "tnum"),
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/** كبسولة فوق الصور: أيقونة + نص + عداد. */
@Composable
fun CountdownPill(
    remainingMillis: Long,
    modifier: Modifier = Modifier,
    label: String = "المتبقي للإغلاق",
) {
    val urgent = remainingMillis < 60_000
    val tint = if (urgent) UrgentOnMedia else OnMedia
    Row(
        modifier
            .clip(CircleShape)
            .background(MediaScrim)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(Icons.Filled.Timer, null, tint = tint, modifier = Modifier.size(16.dp))
        if (label.isNotEmpty()) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = OnMedia.copy(alpha = 0.8f))
        }
        CountdownText(remainingMillis, color = tint)
    }
}
