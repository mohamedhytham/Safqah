package com.safqah.app.feature.mylistings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.safqah.app.R
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.AuctionCardSkeleton
import com.safqah.app.core.designsystem.components.CountdownText
import com.safqah.app.core.designsystem.components.EmptyView
import com.safqah.app.core.designsystem.components.ErrorView
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.core.designsystem.components.SubScreenTopBar
import com.safqah.app.core.i18n.Text
import com.safqah.app.core.qr.QrLinks
import com.safqah.app.core.util.rememberNowMillis
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.AuctionStatus
import com.safqah.app.domain.model.RatingRole
import com.safqah.app.feature.qr.QrSheet
import com.safqah.app.feature.rating.RatingSheet
import com.safqah.app.feature.rating.RatingViewModel
import com.safqah.app.feature.rating.StarsRow

/** مزاداتي: المزادات اللي أنا أضفتها (بائع) + QR + تقييم المشتري بعد الانتهاء. */
@Composable
fun MyListingsScreen(
    onBack: () -> Unit,
    onOpen: (String, AuctionCategory) -> Unit,
    onAdd: () -> Unit,
    viewModel: MyListingsViewModel = viewModel(),
    ratingViewModel: RatingViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var qrFor by remember { mutableStateOf<Auction?>(null) }
    var rateFor by remember { mutableStateOf<Auction?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val ratingMessage by ratingViewModel.message.collectAsStateWithLifecycle()
    LaunchedEffect(ratingMessage) {
        ratingMessage?.let {
            snackbar.showSnackbar(com.safqah.app.core.i18n.tr(it))
            ratingViewModel.clearMessage()
        }
    }
    val now by rememberNowMillis()
    val ratings by ratingViewModel.ratings.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize().background(SafqahBackground)) {
        Column(Modifier.fillMaxSize()) {
            SubScreenTopBar(title = "مزاداتي", onBack = onBack) {
                IconButton(onClick = onAdd) { Icon(Icons.Filled.Add, "مزاد جديد", tint = AccentText) }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when {
                    state.isLoading && state.items.isEmpty() -> items(2) { AuctionCardSkeleton() }
                    state.error != null -> item { ErrorView(state.error!!, onRetry = viewModel::refresh) }
                    state.items.isEmpty() -> item {
                        EmptyView(
                            title = "لم تضف أي مزاد بعد",
                            subtitle = "أضف سيارة أو عقاراً أو ساعة وابدأ استقبال العطاءات.",
                            icon = Icons.Filled.Storefront,
                            actionLabel = "مزاد جديد",
                            onAction = onAdd,
                        )
                    }
                    else -> items(state.items, key = { it.id }) { a ->
                        ListingRow(
                            auction = a,
                            now = now,
                            rated = ratings["${a.id}:${RatingRole.BUYER.name}"]?.stars,
                            onClick = { onOpen(a.id, a.category) },
                            onQr = { qrFor = a },
                            onRate = { rateFor = a },
                        )
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp))
    }

    qrFor?.let { QrSheet(title = it.title, link = QrLinks.forAuction(it), onDismiss = { qrFor = null }) }
    rateFor?.let { a ->
        RatingSheet(
            role = RatingRole.BUYER,
            targetName = "الفائز بالمزاد",
            auctionTitle = a.title,
            onSubmit = { stars, tags, comment ->
                ratingViewModel.submit(a, RatingRole.BUYER, stars, tags, comment)
                rateFor = null
            },
            onDismiss = { rateFor = null },
        )
    }
}

@Composable
private fun ListingRow(
    auction: Auction,
    now: Long,
    rated: Int?,
    onClick: () -> Unit,
    onQr: () -> Unit,
    onRate: () -> Unit,
) {
    val statusText = when (auction.status) {
        AuctionStatus.LIVE -> "جارية"
        AuctionStatus.UPCOMING -> "قريباً"
        AuctionStatus.ENDED -> "منتهية"
    }
    val statusColor = when (auction.status) {
        AuctionStatus.LIVE -> Success
        AuctionStatus.UPCOMING -> Warning
        AuctionStatus.ENDED -> OnSurfaceMuted
    }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).then(Modifier),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(onClick = onClick, color = SurfaceLow, shape = MaterialTheme.shapes.medium) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AsyncImage(
                        model = auction.imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.ph_showroom),
                        error = painterResource(R.drawable.ph_showroom),
                        modifier = Modifier.size(84.dp).clip(MaterialTheme.shapes.medium).background(SurfaceHigh),
                    )
                    Column(Modifier.widthIn(max = 220.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                            Text(statusText, style = MaterialTheme.typography.labelSmall, color = statusColor)
                            Text(auction.category.label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                        }
                        Text(auction.title, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText, maxLines = 2)
                        PriceText(auction.currentBid, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("${auction.bidsCount} عطاء", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            when (auction.status) {
                AuctionStatus.LIVE -> CountdownText((auction.endsAtMillis - now).coerceAtLeast(0), color = LiveRed)
                AuctionStatus.UPCOMING -> Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("يبدأ بعد", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    CountdownText((auction.startsAtMillis - now).coerceAtLeast(0), color = Warning)
                }
                AuctionStatus.ENDED -> Unit
            }
            IconButton(onClick = onQr, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.QrCode2, "QR", tint = AccentText)
            }
        }
        if (auction.status == AuctionStatus.ENDED && auction.bidsCount > 0) {
            if (rated != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Star, null, tint = RatingStar, modifier = Modifier.size(16.dp))
                    Text("تقييمك للمشتري", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    StarsRow(rated.toDouble())
                }
            } else {
                Button(
                    onClick = onRate,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                ) {
                    Icon(Icons.Filled.Star, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("قيّم المشتري", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
