package com.safqah.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.QrCodeScanner
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.safqah.app.core.i18n.tr
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.AuctionCardSkeleton
import com.safqah.app.core.qr.QrLinks
import com.safqah.app.core.qr.scanQr
import com.safqah.app.core.designsystem.components.EmptyView
import com.safqah.app.core.designsystem.components.ErrorView
import com.safqah.app.core.designsystem.components.SafqahSearchField
import com.safqah.app.core.designsystem.components.SafqahTopBar
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.feature.category.components.CategoryAuctionCard
import com.safqah.app.feature.home.components.CategoryChipsRow
import com.safqah.app.feature.home.components.EndingSoonCard
import com.safqah.app.feature.home.components.HomeFilterSheet
import com.safqah.app.feature.home.components.LiveAuctionCard
import com.safqah.app.core.i18n.Text

@Composable
fun HomeScreen(
    onOpenAuction: (String) -> Unit,
    onOpenAsset: (String) -> Unit,
    onOpenCategory: (AuctionCategory) -> Unit,
    onAddListing: () -> Unit = {},
    onScanTarget: (QrLinks.Target) -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showFilters by remember { mutableStateOf(false) }

    fun openAuction(auction: Auction) {
        if (auction.category == AuctionCategory.REAL_ESTATE) onOpenAsset(auction.id)
        else onOpenAuction(auction.id)
    }

    Box(Modifier.fillMaxSize().background(SafqahBackground)) {
    Column(Modifier.fillMaxSize()) {
        SafqahTopBar(walletBalance = state.walletBalance)
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SafqahSearchField(
                        value = state.query,
                        onValueChange = viewModel::onQueryChange,
                        filterActive = state.filters.activeCount > 0,
                        onFilterClick = { showFilters = true },
                        modifier = Modifier.weight(1f),
                    )
                    // مسح QR: يفتح المزاد أو العقار مباشرة
                    FilledIconButton(
                        onClick = {
                            scanQr(
                                context,
                                onResult = { raw ->
                                    val target = QrLinks.parse(raw)
                                    if (target != null) onScanTarget(target)
                                    else Toast.makeText(context, tr("هذا الكود ليس من تطبيق صفقة"), Toast.LENGTH_SHORT).show()
                                },
                                onError = { msg ->
                                    if (msg.isNotBlank()) {
                                        Toast.makeText(context, tr("تعذر فتح الماسح على هذا الجهاز"), Toast.LENGTH_SHORT).show()
                                    }
                                },
                            )
                        },
                        modifier = Modifier.size(52.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = AccentContainer, contentColor = OnAccentContainer),
                    ) { Icon(Icons.Filled.QrCodeScanner, contentDescription = "مسح QR") }
                }
            }
            item {
                CategoryChipsRow(
                    selected = state.filters.category,
                    onSelected = { category ->
                        if (category == AuctionCategory.ALL) viewModel.onCategorySelected(category)
                        else onOpenCategory(category)
                    },
                )
            }
            if (state.filters.activeCount > 0) {
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            "فلاتر مفعّلة (${state.filters.activeCount})",
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentText,
                        )
                        TextButton(onClick = viewModel::resetFilters) {
                            Text("مسح الكل", color = Danger, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            when {
                state.isLoading && state.streaming.isEmpty() && state.endingSoon.isEmpty() && state.results.isEmpty() -> {
                    items(3) { AuctionCardSkeleton() }
                }
                state.error != null -> {
                    item(key = "error") { ErrorView(state.error!!, onRetry = viewModel::refresh) }
                }
                state.isSearching -> {
                    item(key = "results_header") {
                        SectionHeader(
                            title = "نتائج البحث",
                            icon = Icons.Filled.Sensors,
                            trailing = "${state.results.size} مزاد",
                        )
                    }
                    if (state.results.isEmpty()) {
                        item(key = "no_results") {
                            EmptyView(
                                title = "لا توجد نتائج مطابقة",
                                subtitle = "جرّب كلمات أبسط أو امسح الفلاتر.",
                                actionLabel = "مسح البحث والفلاتر",
                                onAction = viewModel::clearSearch,
                            )
                        }
                    } else {
                        items(state.results, key = { it.id }) { auction ->
                            CategoryAuctionCard(
                                auction = auction,
                                reminded = false,
                                onClick = { openAuction(auction) },
                                onRemind = {},
                            )
                        }
                    }
                }
                else -> {
                    if (state.streaming.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "مزادات تبث الآن",
                                icon = Icons.Filled.Sensors,
                                trailing = "${state.streaming.size} مزاد",
                            )
                        }
                        items(state.streaming, key = { it.id }) { auction ->
                            LiveAuctionCard(auction = auction, onJoin = { openAuction(auction) })
                        }
                    }
                    if (state.endingSoon.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "مزادات تنتهي قريباً",
                                icon = Icons.Filled.HourglassBottom,
                            )
                        }
                        items(state.endingSoon, key = { it.id }) { auction ->
                            EndingSoonCard(auction = auction, onClick = { openAuction(auction) })
                        }
                    }
                    if (state.streaming.isEmpty() && state.endingSoon.isEmpty()) {
                        item(key = "empty") {
                            EmptyView(title = "لا توجد مزادات جارية الآن", subtitle = "تابع الأقسام أو أضف مزادك الجديد.")
                        }
                    }
                }
            }
        }
    }
    ExtendedFloatingActionButton(
        onClick = onAddListing,
        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
        containerColor = Accent,
        contentColor = OnAccent,
        icon = { Icon(Icons.Filled.Add, null) },
        text = { Text("مزاد جديد", style = MaterialTheme.typography.labelLarge) },
    )
    }

    if (showFilters) {
        HomeFilterSheet(
            filters = state.filters,
            onApply = viewModel::applyFilters,
            onDismiss = { showFilters = false },
        )
    }
}

@Composable
private fun SectionHeader(title: String, icon: ImageVector, trailing: String? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = AccentText)
            Text(title, style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
        }
        if (trailing != null) {
            Text(trailing, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
        }
    }
}
