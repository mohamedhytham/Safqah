package com.safqah.app.core.designsystem.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.i18n.Text
import com.safqah.app.core.navigation.Route
import com.safqah.app.data.repository.FakeData

private data class BottomItem(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val matchRoute: String,
)

@Composable
fun SafqahBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    val items = listOf(
        BottomItem("الرئيسية", Icons.Filled.Gavel, Route.Home.path, Route.Home.path),
        BottomItem("المباشر", Icons.Filled.Sensors, Route.LiveAuction.create(FakeData.LIVE_ID), Route.LiveAuction.path),
        BottomItem("مزايداتي", Icons.Filled.HistoryEdu, Route.MyBids.path, Route.MyBids.path),
        BottomItem("المحفظة", Icons.Filled.AccountBalanceWallet, Route.Wallet.path, Route.Wallet.path),
    )
    NavigationBar(containerColor = SurfaceLow, tonalElevation = 0.dp) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.matchRoute,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AccentText,
                    selectedTextColor = AccentText,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = OnSurfaceMuted,
                    unselectedTextColor = OnSurfaceMuted,
                ),
            )
        }
    }
}
