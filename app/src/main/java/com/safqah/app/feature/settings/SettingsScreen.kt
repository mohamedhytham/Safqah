package com.safqah.app.feature.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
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
import com.safqah.app.core.i18n.AppLanguage
import com.safqah.app.core.util.AppCurrency
import com.safqah.app.core.designsystem.components.SubScreenTopBar
import com.safqah.app.core.navigation.LocalAppActions
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.ThemeMode
import com.safqah.app.core.i18n.Text

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenCards: () -> Unit,
    viewModel: SettingsViewModel = viewModel(),
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val notif by viewModel.notificationSettings.collectAsStateWithLifecycle()
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val actions = LocalAppActions.current
    val user = actions.user
    val context = LocalContext.current
    val helper = AppModule.notificationHelper
    var systemEnabled by remember { mutableStateOf(helper.areEnabled()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { systemEnabled = helper.areEnabled() }

    Column(Modifier.fillMaxSize().background(SafqahBackground)) {
        SubScreenTopBar(title = "الإعدادات", onBack = onBack)

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ---------- المظهر ----------
            SettingsSection("المظهر", Icons.Filled.Brightness4) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { viewModel.setThemeMode(mode) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            colors = RadioButtonDefaults.colors(selectedColor = Accent),
                        )
                        Text(mode.label, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                    }
                }
            }

            // ---------- اللغة ----------
            SettingsSection("اللغة", Icons.Filled.Language) {
                AppLanguage.entries.forEach { lang ->
                    OptionRow(lang.nativeName, language == lang) { viewModel.setLanguage(lang) }
                }
            }

            // ---------- العملة ----------
            SettingsSection("العملة", Icons.Filled.Payments) {
                AppCurrency.entries.forEach { c ->
                    OptionRow("${c.label} (${c.symbol})", currency == c) { viewModel.setCurrency(c) }
                }
                Text(
                    "أسعار الصرف تقريبية: 1 دولار ≈ 50 جنيه • 1 ريال ≈ 13.3 جنيه",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                )
            }

            // ---------- الإشعارات ----------
            SettingsSection("الإشعارات", Icons.Filled.Notifications) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("إشعارات الجهاز", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                        Text(
                            if (systemEnabled) "مفعّلة" else "غير مفعّلة. اضغط لفتح إعدادات الجهاز",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (systemEnabled) Success else Danger,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            )
                        },
                        shape = MaterialTheme.shapes.medium,
                    ) { Text("فتح", color = AccentText, style = MaterialTheme.typography.labelLarge) }
                }
                HorizontalDivider(color = OutlineSoft)
                SwitchRow("تنبيهات المزايدات", "عطاءك، تجاوز عطاءك", notif.bids, viewModel::setBids)
                SwitchRow("تنبيهات المحفظة", "إيداع، سحب، حجز تأمين", notif.wallet, viewModel::setWallet)
                SwitchRow("تنبيهات المزادات", "بدء المزاد ونهايته والتذكيرات", notif.auctions, viewModel::setAuctions)
            }

            // ---------- الحساب ----------
            SettingsSection("الحساب", Icons.Filled.Person) {
                if (user != null) {
                    Text(user.name, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                    Text(user.email, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
                    OutlinedButton(
                        onClick = actions.signOut,
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Danger, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تسجيل الخروج", color = Danger, style = MaterialTheme.typography.labelLarge)
                    }
                } else {
                    Text(
                        "لم تربط حساب Gmail بعد.",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceMuted,
                    )
                    Button(
                        onClick = actions.signIn,
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Login, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("المتابعة بحساب Google", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // ---------- الدفع ----------
            SettingsSection("الدفع", Icons.Filled.CreditCard) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenCards)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("إدارة البطاقات المحفوظة", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                    Text("‹", style = MaterialTheme.typography.titleMedium, color = OnSurfaceMuted)
                }
            }

            // ---------- عن التطبيق ----------
            SettingsSection("عن التطبيق", Icons.Filled.Info) {
                Text("صفقة • الإصدار 2.0", style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
                Text(
                    "منصة مزادات حية للسيارات والعقارات والساعات والمجوهرات.",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceMuted,
                )
            }
        }
    }
}

@Composable
private fun OptionRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Accent),
        )
        Text(text, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
    }
}

@Composable
private fun SettingsSection(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceLow)
            .border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, null, tint = AccentText, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = OnSurfaceText)
        }
        content()
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = OnSurfaceText)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = OnSurfaceMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = OnAccent,
                checkedTrackColor = Accent,
                uncheckedThumbColor = OnSurfaceMuted,
                uncheckedTrackColor = SurfaceHigh,
                uncheckedBorderColor = OutlineSoft,
            ),
        )
    }
}
