package com.safqah.app.feature.home.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.core.i18n.Text

@Composable
fun CategoryChipsRow(
    selected: AuctionCategory,
    onSelected: (AuctionCategory) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        items(AuctionCategory.entries.toList()) { category ->
            val isSelected = category == selected
            Surface(
                onClick = { onSelected(category) },
                shape = MaterialTheme.shapes.large,
                color = if (isSelected) Accent else SurfaceHigh,
                border = BorderStroke(1.dp, if (isSelected) Accent else OutlineSoft),
            ) {
                Text(
                    category.label,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) OnAccent else OnSurfaceText,
                )
            }
        }
    }
}
