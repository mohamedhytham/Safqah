package com.safqah.app.feature.assetdetails.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.CountdownText
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.domain.model.Asset
import com.safqah.app.core.i18n.Text

@Composable
fun AuctionTermsCard(
    asset: Asset,
    remainingToStartMillis: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Gavel, null, tint = AccentText)
            Text("شروط ومعايير المزاد", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
        }
        Column(
            Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .background(SurfaceLow)
                .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("السعر الافتتاحي المعتمد", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    PriceText(asset.startingPrice, color = OnSurfaceText)
                }
                Text(
                    "السعر الأساسي",
                    modifier = Modifier
                        .clip(MaterialTheme.shapes.small)
                        .background(SurfaceHigh)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                )
            }
            HorizontalDivider(color = OutlineSoft)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("الحد الأدنى للزيادة", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    PriceText(asset.minIncrement, color = OnSurfaceText, style = MaterialTheme.typography.titleMedium)
                    Text("لكل عطاء مباشر", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("مبلغ التأمين المسترد", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    PriceText(asset.depositAmount, style = MaterialTheme.typography.titleMedium)
                    Text("مسترجع بالكامل فوراً", style = MaterialTheme.typography.labelSmall, color = Success)
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(SurfaceHigh)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Filled.Schedule, null, tint = AccentText)
                Column(Modifier.weight(1f)) {
                    Text("موعد انطلاق المزاد", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    Text(com.safqah.app.core.util.TimeFormatter.formatSchedule(asset.startsAtMillis), style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("متبقي", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    CountdownText(remainingToStartMillis, color = AccentText)
                }
            }
        }
    }
}
