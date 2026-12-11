package com.safqah.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import com.safqah.app.core.designsystem.Accent
import com.safqah.app.core.designsystem.OnAccent

/** لوجو صفقة: دائرة لبنية فيها مطرقة المزاد. */
@Composable
fun AppLogo(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).clip(CircleShape).background(Accent),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.Gavel,
            contentDescription = "صفقة",
            tint = OnAccent,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}
