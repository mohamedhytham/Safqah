package com.safqah.app.feature.mybids.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.*
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.util.rememberNowMillis
import com.safqah.app.domain.model.MyBid
import com.safqah.app.domain.model.MyBidState
import com.safqah.app.domain.model.Rating
import com.safqah.app.feature.rating.StarsRow
import com.safqah.app.core.i18n.Text

@Composable
fun MyBidCard(
    bid: MyBid,
    onOpenAuction: () -> Unit,
    onInfo: (String) -> Unit,
    modifier: Modifier = Modifier,
    rated: Rating? = null,
    onRate: () -> Unit = {},
) {
    val auction = bid.auction
    val now by rememberNowMillis()
    val remaining = (auction.endsAtMillis - now).coerceAtLeast(0L)
    val isWon = bid.state == MyBidState.WON
    val isFinished = bid.state == MyBidState.WON || bid.state == MyBidState.LOST
    val progress = if (isFinished) null else remaining.toFloat() / auction.totalDurationMillis

    val statusBadge: @Composable () -> Unit = {
        if (isWon) {
            StatusBadge("صفقة رابحة تم ترسيتها", OnMedia, icon = Icons.Filled.EmojiEvents)
        } else if (isFinished) {
            StatusBadge("انتهى المزاد", OnMedia, icon = Icons.Filled.Flag)
        } else {
            LiveBadge(text = if (remaining < 60_000) "مباشر - الثواني الأخيرة" else "مباشر الآن")
        }
    }
    val timerPill: (@Composable () -> Unit)? = if (isFinished) null else {
        @Composable { CountdownPill(remaining, label = "") }
    }

    AuctionCard(
        imageUrl = auction.imageUrl,
        imageHeight = 170.dp,
        modifier = modifier,
        progress = progress,
        topStart = statusBadge,
        topEnd = timerPill,
    ) {
        Text(auction.categoryLabel, style = MaterialTheme.typography.labelSmall, color = AccentText)
        Text(auction.title, style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)

        when (bid.state) {
            MyBidState.WINNING -> {
                StateBanner(
                    color = Success,
                    icon = Icons.Filled.EmojiEvents,
                    title = "أنت المزايد الأعلى حالياً",
                    subtitle = "تم حجز عطاءك الرسمي برقم #${bid.reference}",
                    tag = "متصدر",
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("عطاؤك المتصدر", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                        PriceText(bid.myAmount)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("الحد الأدنى للزيادة", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                        Text(
                            "${CurrencyFormatter.signed(auction.minIncrement)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnSurfaceText,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenAuction,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, OutlineSoft),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceHigh, contentColor = OnSurfaceText),
                ) {
                    Icon(Icons.Filled.Shield, null, tint = AccentText, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "تعزيز العطاء بـ ${CurrencyFormatter.signed(auction.minIncrement)}",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            MyBidState.OUTBID -> {
                val diff = auction.currentBid - bid.myAmount
                val suggested = auction.currentBid + auction.minIncrement
                StateBanner(
                    color = Danger,
                    icon = Icons.Filled.Warning,
                    title = "تم تجاوز سعرك بمقدار ${CurrencyFormatter.money(diff)}",
                    subtitle = "عطاؤك السابق: ${CurrencyFormatter.money(bid.myAmount)}",
                    tag = "تراجع",
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("العطاء الأعلى الحالي", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                        PriceText(auction.currentBid)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("مزايدة مقترحة", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                        PriceText(suggested, color = OnSurfaceText, style = MaterialTheme.typography.headlineSmall)
                    }
                }
                PrimaryBidButton(
                    label = "زايد فوراً بـ ${CurrencyFormatter.money(suggested)} لاستعادة الصدارة",
                    onClick = onOpenAuction,
                )
            }

            MyBidState.WON -> {
                StateBanner(
                    color = Accent,
                    icon = Icons.Filled.CheckCircle,
                    title = "مبارك! الصفقة مسجلة باسمك",
                    subtitle = "الترسية النهائية: ${CurrencyFormatter.sar(bid.myAmount)}",
                    tag = "مكتمل",
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onInfo("جارٍ تجهيز العقد والشهادة") },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, OutlineSoft),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceHigh, contentColor = OnSurfaceText),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) {
                        Icon(Icons.Filled.Description, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("العقد والشهادة", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onInfo("سيتم التواصل معك لتحديد موعد الاستلام") },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                    ) {
                        Icon(Icons.Filled.LocalShipping, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إجراءات الاستلام", style = MaterialTheme.typography.labelLarge)
                    }
                }
                RateSellerRow(rated = rated, sellerName = auction.sellerName, onRate = onRate)
            }

            MyBidState.LOST -> {
                StateBanner(
                    color = OnSurfaceMuted,
                    icon = Icons.Filled.Flag,
                    title = "انتهى المزاد ولم تفز",
                    subtitle = "السعر النهائي ${CurrencyFormatter.money(auction.currentBid)} • عطاؤك ${CurrencyFormatter.money(bid.myAmount)}",
                    tag = "منتهي",
                )
                Text(
                    "تم إرجاع التأمين المحجوز إلى رصيدك المتاح.",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun StateBanner(
    color: Color,
    icon: ImageVector,
    title: String,
    subtitle: String,
    tag: String,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.35f), MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = color)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
        }
        Text(
            tag,
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .background(color.copy(alpha = 0.2f))
                .padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}

@Composable
private fun RateSellerRow(rated: Rating?, sellerName: String, onRate: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(SurfaceHigh)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Icons.Filled.Star, null, tint = RatingStar, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (rated != null) "تقييمك للبائع" else "كيف كانت تجربتك مع $sellerName؟",
                style = MaterialTheme.typography.labelLarge,
                color = OnSurfaceText,
            )
            if (rated != null) StarsRow(rated.stars.toDouble())
        }
        if (rated == null) {
            TextButton(onClick = onRate) {
                Text("قيّم الآن", color = AccentText, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
