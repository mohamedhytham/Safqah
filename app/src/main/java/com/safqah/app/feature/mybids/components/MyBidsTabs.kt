package com.safqah.app.feature.mybids.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.feature.mybids.MyBidsTab
import com.safqah.app.core.i18n.Text

@Composable
fun MyBidsTabs(
    selected: MyBidsTab,
    activeCount: Int,
    wonCount: Int,
    pastCount: Int,
    onSelect: (MyBidsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        MyBidsTab.entries.forEach { tab ->
            val isSelected = tab == selected
            val count = when (tab) {
                MyBidsTab.ACTIVE -> activeCount
                MyBidsTab.WON -> wonCount
                MyBidsTab.PAST -> pastCount
            }
            Surface(
                onClick = { onSelect(tab) },
                modifier = Modifier.weight(1f),
                shape = MaterialTheme.shapes.medium,
                color = if (isSelected) Accent else Color.Transparent,
            ) {
                Row(
                    Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) OnAccent else OnSurfaceMuted,
                    )
                    if (count > 0) {
                        Text(
                            "$count",
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) OnAccent.copy(alpha = 0.2f) else SurfaceHigh)
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) OnAccent else OnSurfaceText,
                        )
                    }
                }
            }
        }
    }
}
