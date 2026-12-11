package com.safqah.app.feature.notifications

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.SubScreenTopBar
import com.safqah.app.core.util.TimeFormatter
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.AppNotification
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.core.i18n.Text

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    viewModel: NotificationsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val helper = AppModule.notificationHelper
    var systemEnabled by remember { mutableStateOf(helper.areEnabled()) }

    // حدّث الحالة لما المستخدم يرجع من إعدادات الجهاز
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { systemEnabled = helper.areEnabled() }

    fun openSystemSettings() {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        context.startActivity(intent)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        systemEnabled = helper.areEnabled()
        if (!granted) openSystemSettings()
    }

    fun enableSystemNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && !helper.hasPermission()) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openSystemSettings()
        }
    }

    Column(Modifier.fillMaxSize().background(SafqahBackground)) {
        SubScreenTopBar(title = "الإشعارات", onBack = onBack) {
            if (state.unread > 0) {
                TextButton(onClick = viewModel::markAllRead) {
                    Icon(Icons.Filled.DoneAll, null, tint = AccentText, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("قراءة الكل", style = MaterialTheme.typography.labelSmall, color = AccentText)
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "status") {
                SystemStatusCard(
                    enabled = systemEnabled,
                    onEnable = ::enableSystemNotifications,
                    onTest = {
                        viewModel.sendTest()
                        if (!systemEnabled) {
                            Toast.makeText(context, "فعّل إشعارات الجهاز عشان يظهر الإشعار فوق", Toast.LENGTH_LONG).show()
                        }
                    },
                )
            }
            if (state.items.isEmpty()) {
                item(key = "empty") {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("لا توجد إشعارات", color = OnSurfaceMuted, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            items(state.items, key = { it.id }) { item ->
                NotificationRow(item = item, onClick = { viewModel.markRead(item.id) })
            }
        }
    }
}

@Composable
private fun SystemStatusCard(
    enabled: Boolean,
    onEnable: () -> Unit,
    onTest: () -> Unit,
) {
    val color = if (enabled) Success else Danger
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceLow)
            .border(1.dp, color.copy(alpha = 0.4f), MaterialTheme.shapes.large)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(
                if (enabled) Icons.Filled.NotificationsActive else Icons.Filled.Notifications,
                null, tint = color, modifier = Modifier.size(28.dp),
            )
            Column(Modifier.weight(1f)) {
                Text("إشعارات الجهاز", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                Text(
                    if (enabled) "مفعّلة: هتوصلك تنبيهات المزادات والمحفظة" else "غير مفعّلة: مش هتظهر لك تنبيهات خارج التطبيق",
                    style = MaterialTheme.typography.labelSmall,
                    color = color,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!enabled) {
                Button(
                    onClick = onEnable,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                ) { Text("تفعيل الإشعارات", style = MaterialTheme.typography.labelLarge) }
            }
            OutlinedButton(
                onClick = onTest,
                shape = MaterialTheme.shapes.medium,
            ) { Text("إرسال إشعار تجريبي", style = MaterialTheme.typography.labelLarge, color = AccentText) }
        }
    }
}

@Composable
private fun NotificationType.tint() = when (this) {
    NotificationType.OUTBID -> Danger
    NotificationType.ENDING_SOON -> Warning
    NotificationType.AUCTION_RESULT -> Success
    NotificationType.RATING -> RatingStar
    else -> AccentText
}

private fun NotificationType.icon(): ImageVector = when (this) {
    NotificationType.BID -> Icons.Filled.Gavel
    NotificationType.OUTBID -> Icons.Filled.Warning
    NotificationType.WALLET -> Icons.Filled.AccountBalanceWallet
    NotificationType.AUCTION -> Icons.Filled.Timer
    NotificationType.ENDING_SOON -> Icons.Filled.HourglassBottom
    NotificationType.AUCTION_RESULT -> Icons.Filled.EmojiEvents
    NotificationType.RATING -> Icons.Filled.Star
    NotificationType.ACCOUNT -> Icons.Filled.Person
    NotificationType.SYSTEM -> Icons.Filled.Notifications
}

@Composable
private fun NotificationRow(item: AppNotification, onClick: () -> Unit) {
    val now = System.currentTimeMillis()
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(if (item.read) SurfaceLow else Accent.copy(alpha = 0.08f))
            .border(1.dp, if (item.read) OutlineSoft else Accent.copy(alpha = 0.4f), MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(SurfaceHigh),
            contentAlignment = Alignment.Center,
        ) { Icon(item.type.icon(), null, tint = item.type.tint(), modifier = Modifier.size(20.dp)) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.title, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
            Text(item.body, style = MaterialTheme.typography.bodySmall, color = OnSurfaceMuted)
            Text(
                TimeFormatter.formatAgoMillis(now - item.timeMillis),
                style = MaterialTheme.typography.labelSmall,
                color = OutlineColor,
            )
        }
        if (!item.read) {
            Box(Modifier.padding(top = 6.dp).size(8.dp).background(Accent, CircleShape))
        }
    }
}
