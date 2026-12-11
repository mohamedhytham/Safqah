package com.safqah.app.feature.liveauction

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.ErrorView
import com.safqah.app.core.designsystem.components.LoadingView
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.core.util.rememberNowMillis
import com.safqah.app.domain.model.AuctionStatus
import com.safqah.app.domain.model.RatingRole
import com.safqah.app.feature.liveauction.components.*
import com.safqah.app.feature.onetapbid.OneTapBidSheet
import com.safqah.app.core.qr.QrLinks
import com.safqah.app.feature.qr.QrShareRow
import com.safqah.app.feature.qr.QrSheet
import com.safqah.app.feature.rating.RatingSheet
import com.safqah.app.feature.rating.RatingViewModel
import com.safqah.app.core.i18n.Text

@Composable
fun LiveAuctionScreen(
    auctionId: String,
    onBack: () -> Unit,
    viewModel: LiveAuctionViewModel = viewModel(),
    ratingViewModel: RatingViewModel = viewModel(),
) {
    LaunchedEffect(auctionId) { viewModel.load(auctionId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ratings by ratingViewModel.ratings.collectAsStateWithLifecycle()
    val ratingMessage by ratingViewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showRating by remember { mutableStateOf(false) }
    var showQr by remember { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(com.safqah.app.core.i18n.tr(it))
            viewModel.clearMessage()
        }
    }
    LaunchedEffect(ratingMessage) {
        ratingMessage?.let {
            snackbarHostState.showSnackbar(com.safqah.app.core.i18n.tr(it))
            ratingViewModel.clearMessage()
        }
    }

    val auction = state.auction
    Box(Modifier.fillMaxSize().background(SafqahBackground)) {
        when {
            state.error != null && auction == null -> ErrorView(
                state.error!!, Modifier.align(Alignment.Center), onRetry = viewModel::retry, onBack = onBack,
            )
            auction == null -> LoadingView()
            else -> {
                val now by rememberNowMillis()
                val remaining = (auction.endsAtMillis - now).coerceAtLeast(0L)
                val progress = remaining.toFloat() / auction.totalDurationMillis
                val live = auction.status == AuctionStatus.LIVE && remaining > 0
                val ended = auction.status == AuctionStatus.ENDED
                val ratingKey = "${auction.id}:${RatingRole.SELLER.name}"

                Column(Modifier.fillMaxSize()) {
                    LiveHeader(auction = auction, remainingMillis = remaining, progress = progress, onBack = onBack)
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (ended) {
                            item(key = "ended") {
                                EndedBanner(
                                    iWon = state.iAmLeading,
                                    finalPrice = state.currentBid,
                                    alreadyRated = ratings.containsKey(ratingKey),
                                    onRate = { showRating = true },
                                )
                            }
                        }
                        item(key = "media") { AssetMediaCard(auction) }
                        item(key = "current") {
                            CurrentBidCard(
                                currentBid = state.currentBid,
                                minIncrement = auction.minIncrement,
                                leader = state.bids.firstOrNull(),
                            )
                        }
                        item(key = "seller") { SellerCard(auction) }
                        item(key = "qr") { QrShareRow(onClick = { showQr = true }) }
                        bidStreamSection(state.bids)
                    }
                    BidActionBar(
                        nextBid = state.nextBid,
                        increments = state.increments,
                        selected = state.selectedIncrement,
                        enabled = live && !auction.isMine,
                        onSelect = viewModel::selectIncrement,
                        onBid = viewModel::openSheet,
                        available = state.available,
                        reserved = state.reserved,
                        loading = state.isSubmitting,
                        insufficientBalance = state.insufficientBalance,
                        label = when {
                            auction.isMine -> "هذا مزادك"
                            ended -> "انتهى المزاد"
                            !live -> "المزاد غير متاح"
                            else -> "زايد الآن بمبلغ"
                        },
                    )
                }

                if (state.showConfirmSheet) {
                    OneTapBidSheet(
                        auction = auction,
                        currentBid = state.currentBid,
                        newBid = state.nextBid,
                        requiredHold = state.requiredHold,
                        isSubmitting = state.isSubmitting,
                        onConfirm = viewModel::confirmBid,
                        onDismiss = viewModel::dismissSheet,
                    )
                }

                if (showQr) {
                    QrSheet(title = auction.title, link = QrLinks.forAuction(auction), onDismiss = { showQr = false })
                }

                if (showRating) {
                    RatingSheet(
                        role = RatingRole.SELLER,
                        targetName = auction.sellerName,
                        auctionTitle = auction.title,
                        onSubmit = { stars, tags, comment ->
                            ratingViewModel.submit(auction, RatingRole.SELLER, stars, tags, comment)
                            showRating = false
                        },
                        onDismiss = { showRating = false },
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 170.dp),
        )
    }
}

@Composable
private fun EndedBanner(iWon: Boolean, finalPrice: Long, alreadyRated: Boolean, onRate: () -> Unit) {
    val color = if (iWon) Success else OnSurfaceMuted
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(color.copy(alpha = 0.10f))
            .border(1.dp, color.copy(alpha = 0.4f), MaterialTheme.shapes.large)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(if (iWon) Icons.Filled.EmojiEvents else Icons.Filled.Flag, null, tint = color)
            Column(Modifier.weight(1f)) {
                Text(
                    if (iWon) "مبروك! فزت بهذا المزاد" else "انتهى هذا المزاد",
                    style = MaterialTheme.typography.labelLarge,
                    color = color,
                )
                Text("السعر النهائي", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
            }
            PriceText(finalPrice, style = MaterialTheme.typography.titleMedium)
        }
        if (iWon) {
            if (alreadyRated) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Star, null, tint = RatingStar, modifier = Modifier.size(16.dp))
                    Text("تم تقييم البائع. شكراً لك", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                }
            } else {
                Button(
                    onClick = onRate,
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                ) {
                    Icon(Icons.Filled.Star, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("قيّم البائع", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
