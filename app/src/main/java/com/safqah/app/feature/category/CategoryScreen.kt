package com.safqah.app.feature.category

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.AuctionCardSkeleton
import com.safqah.app.core.designsystem.components.EmptyView
import com.safqah.app.core.designsystem.components.ErrorView
import com.safqah.app.core.designsystem.components.SafqahSearchField
import com.safqah.app.core.designsystem.components.SubScreenTopBar
import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.feature.category.components.CategoryAuctionCard
import com.safqah.app.core.i18n.Text

@Composable
fun CategoryScreen(
    category: AuctionCategory,
    onBack: () -> Unit,
    onOpenAuction: (String) -> Unit,
    onOpenAsset: (String) -> Unit,
    onAddListing: (AuctionCategory) -> Unit = {},
    viewModel: CategoryViewModel = viewModel(),
) {
    LaunchedEffect(category) { viewModel.load(category) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var sortMenuOpen by remember { mutableStateOf(false) }

    fun openAuction(auction: Auction) {
        if (auction.category == AuctionCategory.REAL_ESTATE) onOpenAsset(auction.id)
        else onOpenAuction(auction.id)
    }

    Column(Modifier.fillMaxSize().background(SafqahBackground)) {
        SubScreenTopBar(title = category.label, onBack = onBack) {
            IconButton(onClick = { onAddListing(category) }) {
                Icon(Icons.Filled.Add, contentDescription = "مزاد جديد", tint = AccentText)
            }
            Box {
                IconButton(onClick = { sortMenuOpen = true }) {
                    Icon(Icons.Filled.Tune, contentDescription = "ترتيب", tint = AccentText)
                }
                DropdownMenu(
                    expanded = sortMenuOpen,
                    onDismissRequest = { sortMenuOpen = false },
                    modifier = Modifier.background(SurfaceMid),
                ) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    option.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (option == state.sort) AccentText else OnSurfaceText,
                                )
                            },
                            onClick = {
                                viewModel.selectSort(option)
                                sortMenuOpen = false
                            },
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(Accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) { Icon(category.icon(), null, tint = AccentText) }
                    Column {
                        Text(category.label, style = MaterialTheme.typography.headlineSmall, color = OnSurfaceText)
                        Text(
                            "${state.counts[StatusFilter.ALL] ?: 0} مزاد • ترتيب: ${state.sort.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceMuted,
                        )
                    }
                }
            }
            item(key = "search") {
                SafqahSearchField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = "ابحث داخل ${category.label}...",
                    showFilter = false,
                )
            }
            item(key = "filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StatusFilter.entries.toList()) { filter ->
                        val selected = filter == state.status
                        Surface(
                            onClick = { viewModel.selectStatus(filter) },
                            shape = MaterialTheme.shapes.large,
                            color = if (selected) Accent else SurfaceHigh,
                            modifier = Modifier.border(
                                1.dp,
                                if (selected) Accent else OutlineSoft,
                                MaterialTheme.shapes.large,
                            ),
                        ) {
                            Text(
                                "${filter.label} (${state.counts[filter] ?: 0})",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) OnAccent else OnSurfaceText,
                            )
                        }
                    }
                }
            }

            when {
                state.isLoading && state.items.isEmpty() -> items(2) { AuctionCardSkeleton() }
                state.error != null -> item(key = "error") { ErrorView(state.error!!, onRetry = viewModel::refresh) }
                state.items.isEmpty() -> item(key = "empty") {
                    EmptyView(
                        title = if (state.query.isNotBlank()) "لا نتائج لـ \"${state.query}\"" else "لا توجد مزادات في هذا القسم حالياً",
                        subtitle = if (state.query.isNotBlank()) "جرّب كلمات أبسط أو غيّر حالة المزاد." else null,
                        actionLabel = if (state.query.isNotBlank()) "مسح البحث" else null,
                        onAction = { viewModel.onQueryChange("") },
                    )
                }
            }
            items(state.items, key = { it.id }) { auction ->
                CategoryAuctionCard(
                    auction = auction,
                    reminded = auction.id in state.reminded,
                    onClick = { openAuction(auction) },
                    onRemind = { viewModel.remind(auction) },
                )
            }
        }
    }
}
