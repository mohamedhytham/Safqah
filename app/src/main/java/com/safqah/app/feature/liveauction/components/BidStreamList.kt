package com.safqah.app.feature.liveauction.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.domain.model.Bid
import com.safqah.app.core.i18n.Text

/** سجل العطاءات اللحظي: عنوان + صفوف. تُستدعى داخل LazyColumn. */
fun LazyListScope.bidStreamSection(bids: List<Bid>) {
    item(key = "bid_stream_header") {
        Row(
            Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.ReceiptLong, null, tint = AccentText)
                Text("سجل العطاءات اللحظي", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(6.dp).background(Success, CircleShape))
                Text("تزامن مباشر (12ms)", style = MaterialTheme.typography.labelSmall, color = Success)
            }
        }
    }
    itemsIndexed(bids, key = { _, bid -> "${bid.bidderId}_${bid.amount}_${bid.placedAtMillis}" }) { index, bid ->
        BidRow(bid = bid, rank = index + 1)
    }
}
