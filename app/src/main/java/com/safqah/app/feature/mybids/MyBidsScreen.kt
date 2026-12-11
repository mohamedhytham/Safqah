package com.safqah.app.feature.mybids

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.SafqahTopBar
import com.safqah.app.domain.model.MyBid
import com.safqah.app.domain.model.RatingRole
import com.safqah.app.feature.rating.RatingSheet
import com.safqah.app.feature.rating.RatingViewModel
import com.safqah.app.feature.mybids.components.DepositSheet
import com.safqah.app.feature.mybids.components.MyBidCard
import com.safqah.app.feature.mybids.components.MyBidsTabs
import com.safqah.app.feature.mybids.components.WalletCard
import com.safqah.app.core.i18n.Text

@Composable
fun MyBidsScreen(
    onOpenAuction: (String) -> Unit,
    onAddCard: () -> Unit,
    onOpenWallet: () -> Unit,
    viewModel: MyBidsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeposit by rememberSaveable { mutableStateOf(false) }
    var cardsAtAdd by rememberSaveable { mutableIntStateOf(-1) }
    var ratingFor by remember { mutableStateOf<MyBid?>(null) }
    val ratingViewModel: RatingViewModel = viewModel()
    val ratingMessage by ratingViewModel.message.collectAsStateWithLifecycle()

    // بعد إضافة بطاقة من نافذة الإيداع: ارجع للنافذة والبطاقة الجديدة ظاهرة ومختارة
    LaunchedEffect(state.cards.size) {
        if (cardsAtAdd >= 0 && state.cards.size > cardsAtAdd) {
            showDeposit = true
            cardsAtAdd = -1
        }
    }
    LaunchedEffect(ratingMessage) {
        ratingMessage?.let {
            viewModel.showMessage(it)
            ratingViewModel.clearMessage()
        }
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(com.safqah.app.core.i18n.tr(it))
            viewModel.clearMessage()
        }
    }

    Box(Modifier.fillMaxSize().background(SafqahBackground)) {
        Column(Modifier.fillMaxSize()) {
            SafqahTopBar()
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                state.wallet?.let { wallet ->
                    item(key = "wallet") {
                        WalletCard(
                            wallet = wallet,
                            onDeposit = { showDeposit = true },
                            onWithdraw = onOpenWallet,
                            onHistory = onOpenWallet,
                        )
                    }
                }
                item(key = "tabs") {
                    MyBidsTabs(
                        selected = state.tab,
                        activeCount = state.activeCount,
                        wonCount = state.wonCount,
                        pastCount = state.pastCount,
                        onSelect = viewModel::selectTab,
                    )
                }
                items(state.bids, key = { it.reference }) { bid ->
                    MyBidCard(
                        bid = bid,
                        onOpenAuction = { onOpenAuction(bid.auction.id) },
                        onInfo = viewModel::showMessage,
                        rated = state.ratings["${bid.auction.id}:${RatingRole.SELLER.name}"],
                        onRate = { ratingFor = bid },
                    )
                }
                if (state.bids.isEmpty()) {
                    item(key = "empty") {
                        Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("لا توجد عناصر في هذا القسم", color = OnSurfaceMuted, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        )
    }

    if (showDeposit) {
        DepositSheet(
            cards = state.cards,
            onAddCard = {
                cardsAtAdd = state.cards.size
                showDeposit = false
                onAddCard()
            },
            onConfirm = { amount, card ->
                viewModel.deposit(amount, card)
                showDeposit = false
            },
            onDismiss = { showDeposit = false },
        )
    }

    ratingFor?.let { bid ->
        RatingSheet(
            role = RatingRole.SELLER,
            targetName = bid.auction.sellerName,
            auctionTitle = bid.auction.title,
            onSubmit = { stars, tags, comment ->
                ratingViewModel.submit(bid.auction, RatingRole.SELLER, stars, tags, comment)
                ratingFor = null
            },
            onDismiss = { ratingFor = null },
        )
    }
}
