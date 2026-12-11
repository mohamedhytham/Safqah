package com.safqah.app.feature.assetdetails.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.i18n.Text

@Composable
fun DepositBar(
    deposit: Long,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().background(SurfaceLow)) {
        HorizontalDivider(color = OutlineSoft)
        Column(
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Lock, null, tint = Success, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "ضمان استرداد التأمين الفوري تلقائياً في حال عدم الترسية",
                    style = MaterialTheme.typography.labelSmall,
                    color = Success,
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onJoin,
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                ) {
                    Icon(Icons.Filled.HowToReg, null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("سدّد الآن وادفع التأمين للمشاركة", style = MaterialTheme.typography.labelLarge)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("تأمين الدخول", style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    Text(
                        "${CurrencyFormatter.compactMoney(deposit)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurfaceText,
                    )
                }
            }
        }
    }
}
