package com.safqah.app.feature.liveauction.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.PrimaryBidButton
import com.safqah.app.core.designsystem.components.QuickBidChip
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.i18n.Text

private val Captions = listOf("الأدنى", "الموصى", "حاسم")

@Composable
fun BidActionBar(
    nextBid: Long,
    increments: List<Long>,
    selected: Long,
    enabled: Boolean,
    onSelect: (Long) -> Unit,
    onBid: () -> Unit,
    available: Long,
    reserved: Long,
    modifier: Modifier = Modifier,
    label: String = "زايد الآن بمبلغ",
    loading: Boolean = false,
    insufficientBalance: Boolean = false,
) {
    Column(modifier.fillMaxWidth().background(SurfaceLow)) {
        HorizontalDivider(color = OutlineSoft)
        Column(
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                increments.forEachIndexed { index, value ->
                    QuickBidChip(
                        amount = value,
                        caption = Captions.getOrElse(index) { "" },
                        selected = value == selected,
                        onClick = { onSelect(value) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            PrimaryBidButton(
                label = label,
                amount = if (enabled || loading) nextBid else null,
                onClick = onBid,
                enabled = enabled,
                loading = loading,
                height = 60.dp,
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        if (insufficientBalance) Icons.Filled.Warning else Icons.Filled.Check, null,
                        tint = if (insufficientBalance) Danger else Success, modifier = Modifier.size(14.dp),
                    )
                    Text(
                        "المتاح: ${CurrencyFormatter.money(available)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (insufficientBalance) Danger else OnSurfaceMuted,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Lock, null, tint = AccentText, modifier = Modifier.size(13.dp))
                    Text(
                        "المحجوز: ${CurrencyFormatter.money(reserved)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AccentText,
                    )
                }
            }
        }
    }
}
