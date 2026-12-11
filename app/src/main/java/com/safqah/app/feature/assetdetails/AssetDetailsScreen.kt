package com.safqah.app.feature.assetdetails

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.util.rememberNowMillis
import com.safqah.app.feature.assetdetails.components.*
import com.safqah.app.core.i18n.Text
import com.safqah.app.core.qr.QrLinks
import com.safqah.app.feature.qr.QrShareRow
import com.safqah.app.feature.qr.QrSheet

@Composable
fun AssetDetailsScreen(
    assetId: String,
    onBack: () -> Unit,
    onJoinAuction: (String) -> Unit,
    viewModel: AssetDetailsViewModel = viewModel(),
) {
    LaunchedEffect(assetId) { viewModel.load(assetId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showQr by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val asset = state.asset

    Box(Modifier.fillMaxSize().background(SafqahBackground)) {
        if (asset == null) {
            if (state.isLoading) {
                com.safqah.app.core.designsystem.components.LoadingView()
            } else {
                com.safqah.app.core.designsystem.components.ErrorView(
                    error = state.error ?: com.safqah.app.core.common.AppError.Unknown(),
                    modifier = Modifier.align(Alignment.Center),
                    onRetry = viewModel::retry,
                    onBack = onBack,
                )
            }
            return@Box
        }

        val now by rememberNowMillis()
        val remainingToStart = (asset.startsAtMillis - now).coerceAtLeast(0L)
        if (showQr) {
            QrSheet(title = asset.title, link = QrLinks.forAsset(asset.id), onDismiss = { showQr = false })
        }

        Column(Modifier.fillMaxSize()) {
            // الشريط العلوي
            Column(Modifier.fillMaxWidth().background(SurfaceLow)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع", tint = OnSurfaceText)
                        }
                        Text("تفاصيل الأصل", style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
                    }
                    Row {
                        IconButton(onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${asset.title} — ${com.safqah.app.core.i18n.tr("مزاد على تطبيق صفقة")}\n${QrLinks.forAsset(asset.id)}")
                            }
                            context.startActivity(Intent.createChooser(send, null))
                        }) { Icon(Icons.Filled.Share, "مشاركة", tint = OnSurfaceText) }
                        IconButton(onClick = viewModel::toggleBookmark) {
                            Icon(
                                if (state.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                "حفظ",
                                tint = if (state.bookmarked) AccentText else OnSurfaceText,
                            )
                        }
                    }
                }
                HorizontalDivider(color = OutlineSoft)
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                item {
                    GalleryHeader(
                        imageUrls = asset.imageUrls,
                        code = asset.code,
                        onVirtualTour = {
                            Toast.makeText(context, "الجولة الافتراضية قريباً", Toast.LENGTH_SHORT).show()
                        },
                    )
                }
                item {
                    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(asset.categoryLabel, style = MaterialTheme.typography.labelSmall, color = AccentText)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Verified, null, tint = Success, modifier = Modifier.size(14.dp))
                                Text(
                                    "كود الصك الإلكتروني: ${asset.electronicDeedNo}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceMuted,
                                )
                            }
                        }
                        Text(asset.title, style = MaterialTheme.typography.headlineMedium, color = OnSurfaceText)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(SurfaceLow)
                                .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(SurfaceHigh),
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Filled.Shield, null, tint = AccentText) }
                            Column(Modifier.weight(1f)) {
                                Text("الجهة الفاحصة المعتمدة", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                                Text(asset.inspectorName, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                            }
                            if (asset.inspectorRating > 0) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Star, null, tint = AccentText, modifier = Modifier.size(16.dp))
                                Text("${asset.inspectorRating}", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                            }
                        }
                    }
                }
                item {
                    QrShareRow(onClick = { showQr = true }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
                item {
                    InspectionCard(
                        report = asset.inspection,
                        onDownload = {
                            Toast.makeText(context, "جارٍ تحميل التقرير الفني", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                item {
                    SpecsGrid(
                        specs = asset.specs,
                        energyTitle = asset.energyTitle,
                        energySubtitle = asset.energySubtitle,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                item {
                    AuctionTermsCard(
                        asset = asset,
                        remainingToStartMillis = remainingToStart,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            DepositBar(
                deposit = asset.depositAmount,
                onJoin = { onJoinAuction(asset.id) },
            )
        }
    }
}
