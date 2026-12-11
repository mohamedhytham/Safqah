package com.safqah.app.feature.onetapbid

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.PrimaryBidButton
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.domain.model.Auction
import com.safqah.app.core.i18n.Text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OneTapBidSheet(
    auction: Auction,
    currentBid: Long,
    newBid: Long,
    requiredHold: Long,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: OneTapBidViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sufficient = state.available >= requiredHold

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceMid,
        dragHandle = { BottomSheetDefaults.DragHandle(color = OutlineColor) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // الرأس
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier.size(44.dp).clip(CircleShape).background(Accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Bolt, null, tint = AccentText) }
                    Column {
                        Text("تأكيد المزايدة السريعة", style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
                        Text(
                            "${auction.title} • مزاد #${auction.id}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceMuted,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(SurfaceHigh),
                ) { Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = OnSurfaceText) }
            }
            HorizontalDivider(color = OutlineSoft)

            // قيمة العطاء الجديد
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(SurfaceLow)
                    .border(1.dp, Accent, MaterialTheme.shapes.large)
                    .padding(vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Bolt, null, tint = AccentText, modifier = Modifier.size(16.dp))
                    Text("قيمة العطاء الجديد المقترح", style = MaterialTheme.typography.labelLarge, color = AccentText)
                }
                PriceText(newBid, style = MaterialTheme.typography.titleLarge.copy(fontSize = 44.sp, lineHeight = 52.sp))
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(SurfaceHigh)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "${CurrencyFormatter.signed(newBid - currentBid)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Success,
                    )
                    Text(
                        "فوق أعلى عطاء حالي (${CurrencyFormatter.money(currentBid)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                }
            }

            // الرصيد والتأمين
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.AccountBalanceWallet,
                    title = "الرصيد المتاح بالمحفظة",
                    value = CurrencyFormatter.sar(state.available),
                    note = if (sufficient) "كافٍ" else "غير كافٍ، أودع رصيداً",
                    noteColor = if (sufficient) Success else Danger,
                )
                InfoCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Filled.Lock,
                    title = "التأمين المحجوز (Escrow)",
                    value = CurrencyFormatter.sar(state.escrow),
                    note = if (requiredHold > 0) "سيُحجز ${CurrencyFormatter.money(requiredHold)} الآن" else "مؤمّن بنكياً",
                    noteColor = if (requiredHold > 0) AccentText else OnSurfaceMuted,
                )
            }

            // أولوية التنفيذ
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(Success.copy(alpha = 0.10f))
                    .border(1.dp, Success.copy(alpha = 0.3f), MaterialTheme.shapes.medium)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.Bolt, null, tint = Success, modifier = Modifier.size(20.dp))
                Text(
                    "أولوية تنفيذ فائقة (12ms) مع حماية ضد القنص اللحظي",
                    style = MaterialTheme.typography.labelSmall,
                    color = Success,
                )
            }

            // تفعيل المزايدة بنقرة واحدة
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(SurfaceLow)
                    .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Checkbox(
                    checked = state.oneTapEnabled,
                    onCheckedChange = viewModel::setOneTap,
                    colors = CheckboxDefaults.colors(checkedColor = Accent, checkmarkColor = OnAccent),
                )
                Column(Modifier.weight(1f)) {
                    Text("تفعيل المزايدة الفورية بنقرة واحدة لاحقاً", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                    Text("إرسال فوري دون طلب شاشة التأكيد في هذه الجلسة", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                }
                Icon(Icons.Filled.TouchApp, null, tint = AccentText)
            }

            PrimaryBidButton(
                label = "تأكيد وإرسال العطاء الآن",
                amount = newBid,
                onClick = onConfirm,
                height = 64.dp,
                enabled = sufficient,
                loading = isSubmitting,
            )
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("تراجع وإلغاء", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
            }
        }
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    value: String,
    note: String,
    noteColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icon, null, tint = OnSurfaceMuted, modifier = Modifier.size(14.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
        }
        Text(value, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
        Text(note, style = MaterialTheme.typography.labelSmall, color = noteColor)
    }
}
