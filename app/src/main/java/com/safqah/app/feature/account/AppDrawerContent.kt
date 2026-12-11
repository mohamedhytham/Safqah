package com.safqah.app.feature.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.navigation.Route
import com.safqah.app.data.repository.FakeData
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.UserProfile
import com.safqah.app.feature.category.icon
import com.safqah.app.core.i18n.Text

const val SCAN_QR_ROUTE = "scan_qr"

private data class DrawerEntry(val label: String, val icon: ImageVector, val route: String)

@Composable
fun AppDrawerContent(
    user: UserProfile?,
    unread: Int,
    signingIn: Boolean,
    currentRoute: String?,
    currentCategory: String?,
    isDark: Boolean,
    onToggleDark: (Boolean) -> Unit,
    onNavigate: (String) -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onAbout: () -> Unit,
) {
    val entries = listOf(
        DrawerEntry("الرئيسية", Icons.Filled.Home, Route.Home.path),
        DrawerEntry("المزاد المباشر", Icons.Filled.Sensors, Route.LiveAuction.create(FakeData.LIVE_ID)),
        DrawerEntry("مزاد جديد", Icons.Filled.AddBox, Route.AddListing.BASE),
        DrawerEntry("مزاداتي", Icons.Filled.Storefront, Route.MyListings.path),
        DrawerEntry("مسح QR", Icons.Filled.QrCodeScanner, SCAN_QR_ROUTE),
        DrawerEntry("مزايداتي", Icons.Filled.Gavel, Route.MyBids.path),
        DrawerEntry("المحفظة", Icons.Filled.AccountBalanceWallet, Route.Wallet.path),
        DrawerEntry("بطاقاتي", Icons.Filled.CreditCard, Route.Cards.path),
        DrawerEntry("الإشعارات", Icons.Filled.Notifications, Route.Notifications.path),
    )

    val itemColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = Accent.copy(alpha = 0.16f),
        selectedIconColor = AccentText,
        selectedTextColor = AccentText,
        unselectedContainerColor = Color.Transparent,
        unselectedIconColor = OnSurfaceMuted,
        unselectedTextColor = OnSurfaceText,
    )

    ModalDrawerSheet(drawerContainerColor = SurfaceLow) {
        // رأس القائمة: الحساب
        Column(
            Modifier
                .fillMaxWidth()
                .background(Accent.copy(alpha = 0.10f))
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier.size(60.dp).clip(CircleShape).background(Accent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = user?.name?.firstOrNull()?.uppercase() ?: "ص",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnAccent,
                )
                if (user?.photoUrl != null) {
                    AsyncImage(
                        model = user.photoUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
            if (user != null) {
                Column {
                    Text(user.name, style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
                    Text(user.email, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("مرحباً بك في صفقة", style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
                    Text(
                        "اربط حساب Gmail لحفظ بياناتك",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                    Button(
                        onClick = onSignIn,
                        enabled = !signingIn,
                        shape = MaterialTheme.shapes.large,
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                    ) {
                        if (signingIn) {
                            CircularProgressIndicator(Modifier.size(18.dp), color = OnAccent, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Login, null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("المتابعة بحساب Google", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            entries.forEach { entry ->
                NavigationDrawerItem(
                    label = { Text(entry.label, style = MaterialTheme.typography.labelLarge) },
                    icon = { Icon(entry.icon, null) },
                    selected = currentRoute == entry.route ||
                        (entry.route.startsWith("auction") && currentRoute == Route.LiveAuction.path),
                    onClick = { onNavigate(entry.route) },
                    badge = {
                        if (entry.route == Route.Notifications.path && unread > 0) {
                            Text(
                                "$unread",
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(LiveRed)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = OnMedia,
                            )
                        }
                    },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                )
            }

            Text(
                "الأقسام",
                modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 12.dp, bottom = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceMuted,
            )
            AuctionCategory.entries.filter { it != AuctionCategory.ALL }.forEach { category ->
                NavigationDrawerItem(
                    label = { Text(category.label, style = MaterialTheme.typography.labelLarge) },
                    icon = { Icon(category.icon(), null) },
                    selected = currentRoute == Route.Category.path && currentCategory == category.name,
                    onClick = { onNavigate(Route.Category.create(category)) },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                )
            }
        }

        HorizontalDivider(color = OutlineSoft, modifier = Modifier.padding(horizontal = 16.dp))

        // مفتاح الوضع الداكن
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(Icons.Filled.Brightness4, null, tint = OnSurfaceMuted)
                Text("الوضع الداكن", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
            }
            Switch(
                checked = isDark,
                onCheckedChange = onToggleDark,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnAccent,
                    checkedTrackColor = Accent,
                    uncheckedThumbColor = OnSurfaceMuted,
                    uncheckedTrackColor = SurfaceHigh,
                    uncheckedBorderColor = OutlineSoft,
                ),
            )
        }

        NavigationDrawerItem(
            label = { Text("الإعدادات", style = MaterialTheme.typography.labelLarge) },
            icon = { Icon(Icons.Filled.Settings, null) },
            selected = currentRoute == Route.Settings.path,
            onClick = { onNavigate(Route.Settings.path) },
            colors = itemColors,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        )
        NavigationDrawerItem(
            label = { Text("عن التطبيق", style = MaterialTheme.typography.labelLarge) },
            icon = { Icon(Icons.Filled.Info, null) },
            selected = false,
            onClick = onAbout,
            colors = itemColors,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        )
        if (user != null) {
            NavigationDrawerItem(
                label = { Text("تسجيل الخروج", style = MaterialTheme.typography.labelLarge) },
                icon = { Icon(Icons.AutoMirrored.Filled.Logout, null) },
                selected = false,
                onClick = onSignOut,
                colors = itemColors,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}
