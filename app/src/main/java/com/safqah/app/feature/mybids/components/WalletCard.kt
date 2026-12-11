package com.safqah.app.feature.mybids.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.PriceText
import com.safqah.app.domain.model.Wallet
import com.safqah.app.core.i18n.Text

@Composable
fun WalletCard(
    wallet: Wallet,
    onDeposit: () -> Unit,
    onWithdraw: () -> Unit,
    onHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(Accent.copy(alpha = 0.16f), SurfaceLow)))
            .border(1.dp, Accent.copy(alpha = 0.4f), MaterialTheme.shapes.large)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.size(40.dp).clip(MaterialTheme.shapes.medium).background(SurfaceHigh),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Filled.AccountBalanceWallet, null, tint = AccentText) }
                Column {
                    Text("المحفظة الاستثمارية الرقمية", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                    Text(wallet.tier, style = MaterialTheme.typography.labelSmall, color = AccentText)
                }
            }
            if (wallet.active) {
                Text(
                    "محفظة مفعّلة",
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Success.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Success,
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BalanceBox(
                modifier = Modifier.weight(1f),
                title = "الرصيد الإجمالي المتاح",
                amount = wallet.available,
                amountColor = AccentText,
                note = "جاهز للمزايدة",
                noteColor = Success,
            )
            BalanceBox(
                modifier = Modifier.weight(1f),
                title = "التأمين المعلق بالمزادات",
                amount = wallet.escrowHeld,
                amountColor = OnSurfaceText,
                note = "محجوز في مزادين",
                noteColor = OnSurfaceMuted,
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onDeposit,
                modifier = Modifier.weight(1.3f).height(46.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Icon(Icons.Filled.AddCircleOutline, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("إيداع رصيد", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onWithdraw,
                modifier = Modifier.weight(1.2f).height(46.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceHigh, contentColor = OnSurfaceText),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Icon(Icons.Filled.ArrowCircleDown, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("سحب المبالغ", style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onHistory,
                modifier = Modifier.weight(1f).height(46.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceHigh, contentColor = OnSurfaceText),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Icon(Icons.Filled.Receipt, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("السجل", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun BalanceBox(
    title: String,
    amount: Long,
    amountColor: androidx.compose.ui.graphics.Color,
    note: String,
    noteColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(SurfaceLowest)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
        PriceText(amount, color = amountColor, style = MaterialTheme.typography.headlineSmall)
        Text(note, style = MaterialTheme.typography.labelSmall, color = noteColor)
    }
}
