package com.safqah.app.feature.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.core.designsystem.components.SafqahTopBar
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.util.TimeFormatter
import com.safqah.app.domain.model.TransactionType
import com.safqah.app.domain.model.WalletTransaction
import com.safqah.app.feature.mybids.components.DepositSheet
import kotlin.math.abs
import com.safqah.app.core.i18n.Text

private enum class WalletSheet { DEPOSIT, WITHDRAW }

@Composable
fun WalletScreen(
    onAddCard: () -> Unit,
    onOpenCards: () -> Unit,
    viewModel: WalletViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var sheet by rememberSaveable { mutableStateOf<WalletSheet?>(null) }
    // لو المستخدم راح يضيف بطاقة من داخل النافذة، نرجّعله النافذة بعد ما يضيفها
    var sheetBeforeAddCard by rememberSaveable { mutableStateOf<WalletSheet?>(null) }
    var cardsAtAdd by rememberSaveable { mutableIntStateOf(-1) }
    LaunchedEffect(state.cards.size) {
        if (cardsAtAdd >= 0 && state.cards.size > cardsAtAdd) {
            sheet = sheetBeforeAddCard
            cardsAtAdd = -1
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
                    item(key = "balance") {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.extraLarge)
                                .background(Brush.linearGradient(listOf(Accent.copy(alpha = 0.22f), SurfaceLow)))
                                .border(1.dp, Accent.copy(alpha = 0.4f), MaterialTheme.shapes.extraLarge)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.AccountBalanceWallet, null, tint = AccentText)
                                Text("رصيدك المتاح", style = MaterialTheme.typography.labelLarge, color = OnSurfaceMuted)
                            }
                            PriceText(wallet.available, style = MaterialTheme.typography.titleLarge.copy(fontSize = 38.sp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MiniStat("تأمين محجوز", CurrencyFormatter.sar(wallet.escrowHeld), Modifier.weight(1f))
                                MiniStat("الإجمالي", CurrencyFormatter.sar(wallet.available + wallet.escrowHeld), Modifier.weight(1f))
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { sheet = WalletSheet.DEPOSIT },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    shape = MaterialTheme.shapes.large,
                                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                                ) {
                                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("إيداع", style = MaterialTheme.typography.labelLarge)
                                }
                                Button(
                                    onClick = { sheet = WalletSheet.WITHDRAW },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    shape = MaterialTheme.shapes.large,
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceHigh, contentColor = OnSurfaceText),
                                ) {
                                    Icon(Icons.Filled.ArrowCircleDown, null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("سحب", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }

                item(key = "cards") {
                    val card = state.cards.firstOrNull { it.isDefault } ?: state.cards.firstOrNull()
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .background(SurfaceLow)
                            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Filled.CreditCard, null, tint = AccentText)
                        Column(Modifier.weight(1f)) {
                            Text("طريقة الدفع الأساسية", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                            Text(
                                card?.let { "${it.brand.label} •••• ${it.last4}" } ?: "لا توجد بطاقة محفوظة",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurfaceText,
                            )
                        }
                        TextButton(onClick = if (card == null) onAddCard else onOpenCards) {
                            Text(if (card == null) "إضافة" else "إدارة", color = AccentText, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                item(key = "history_title") {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Receipt, null, tint = AccentText)
                        Text("سجل العمليات", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
                    }
                }
                if (state.transactions.isEmpty()) {
                    item(key = "empty") {
                        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("لا توجد عمليات بعد", color = OnSurfaceMuted, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                items(state.transactions, key = { it.id }) { tx -> TransactionRow(tx) }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        )
    }

    when (sheet) {
        WalletSheet.DEPOSIT -> DepositSheet(
            cards = state.cards,
            onAddCard = { sheetBeforeAddCard = sheet; cardsAtAdd = state.cards.size; sheet = null; onAddCard() },
            onConfirm = { amount, card -> viewModel.deposit(amount, card); sheet = null },
            onDismiss = { sheet = null },
        )
        WalletSheet.WITHDRAW -> DepositSheet(
            cards = state.cards,
            onAddCard = { sheetBeforeAddCard = sheet; cardsAtAdd = state.cards.size; sheet = null; onAddCard() },
            onConfirm = { amount, card -> viewModel.withdraw(amount, card); sheet = null },
            onDismiss = { sheet = null },
            title = "سحب المبالغ",
            cardsLabel = "اسحب إلى",
            confirmLabel = { "سحب ${CurrencyFormatter.money(it)}" },
            maxAmount = state.wallet?.available ?: 0L,
            footnote = "عملية تجريبية: لا يتم تحويل أي مبلغ فعلي. السحب الحقيقي يحتاج ربط بوابة دفع.",
        )
        null -> Unit
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(SurfaceLowest)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
        Text(value, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
    }
}

@Composable
private fun TransactionRow(tx: WalletTransaction) {
    val incoming = tx.amount > 0
    val now = System.currentTimeMillis()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(SurfaceHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                when (tx.type) {
                    TransactionType.DEPOSIT, TransactionType.REFUND -> Icons.Filled.Add
                    TransactionType.WITHDRAW -> Icons.Filled.ArrowCircleDown
                    TransactionType.HOLD -> Icons.Filled.Lock
                },
                null,
                tint = if (incoming) Success else AccentText,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text(tx.title, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
            Text(
                TimeFormatter.formatAgoMillis(now - tx.timeMillis),
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
            )
        }
        Text(
            "${if (incoming) "+" else "-"} ${CurrencyFormatter.amount(abs(tx.amount))}",
            style = MaterialTheme.typography.labelLarge,
            color = if (incoming) Success else OnSurfaceText,
        )
    }
}
