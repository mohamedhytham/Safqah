package com.safqah.app.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.navigation.LocalAppActions
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.core.i18n.Text

@Composable
fun SafqahTopBar(
    modifier: Modifier = Modifier,
    walletBalance: Long? = null,
    showNotificationDot: Boolean = LocalAppActions.current.hasUnread,
    onMenuClick: () -> Unit = LocalAppActions.current.openDrawer,
    onNotificationsClick: () -> Unit = LocalAppActions.current.openNotifications,
    onWalletClick: () -> Unit = LocalAppActions.current.openWallet,
) {
    Column(modifier.fillMaxWidth().background(SurfaceLow)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMenuClick) {
                    Icon(Icons.Filled.Menu, contentDescription = "القائمة", tint = OnSurfaceMuted)
                }
                Text(
                    "صفقة",
                    style = MaterialTheme.typography.headlineMedium,
                    color = AccentText,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (walletBalance != null) {
                    Row(
                        Modifier
                            .clip(MaterialTheme.shapes.medium)
                            .background(SurfaceHigh)
                            .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
                            .clickable(onClick = onWalletClick)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(Icons.Filled.AccountBalanceWallet, null, tint = AccentText, modifier = Modifier.size(18.dp))
                        Text(
                            "${CurrencyFormatter.money(walletBalance)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceText,
                        )
                    }
                }
                IconButton(onClick = onNotificationsClick) {
                    Box {
                        Icon(Icons.Filled.Notifications, contentDescription = "الإشعارات", tint = OnSurfaceMuted)
                        if (showNotificationDot) {
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .align(Alignment.TopEnd)
                                    .background(LiveRed, CircleShape)
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = OutlineSoft)
    }
}
