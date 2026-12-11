package com.safqah.app.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.i18n.Text

@Composable
fun QuickBidChip(
    amount: Long,
    caption: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) Accent.copy(alpha = 0.14f) else SurfaceHigh,
        border = BorderStroke(1.dp, if (selected) Accent else OutlineSoft),
    ) {
        Column(
            Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "+ ${CurrencyFormatter.amount(amount)}",
                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                color = if (selected) AccentText else OnSurfaceText,
            )
            Text(
                "${CurrencyFormatter.SYMBOL} ($caption)",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
            )
        }
    }
}
