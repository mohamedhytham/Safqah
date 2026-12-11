package com.safqah.app.feature.liveauction.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.domain.model.Bid
import com.safqah.app.core.i18n.Text

@Composable
fun CurrentBidCard(
    currentBid: Long,
    minIncrement: Long,
    leader: Bid?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("أعلى عطاء متصدر حالياً", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                PriceText(currentBid, style = MaterialTheme.typography.titleLarge.copy(fontSize = 34.sp))
            }
            Text(
                "الحد الأدنى للزيادة: ${CurrencyFormatter.money(minIncrement)}",
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Accent.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelSmall,
                color = AccentText,
            )
        }
        HorizontalDivider(color = OutlineSoft)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Shield, null, tint = AccentText, modifier = Modifier.size(22.dp))
                Text(
                    when {
                        leader == null -> "لا توجد عطاءات بعد"
                        leader.isMine -> "أنت المتصدر حالياً"
                        else -> "المزايد #${leader.bidderId} (${leader.city})"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceText,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.CheckCircle, null, tint = Success, modifier = Modifier.size(16.dp))
                Text("مزايدة مؤكدة بنكياً", style = MaterialTheme.typography.labelSmall, color = Success)
            }
        }
    }
}
