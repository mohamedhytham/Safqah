package com.safqah.app

import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.safqah.app.core.designsystem.*
import com.safqah.app.core.designsystem.components.SafqahBottomBar
import com.safqah.app.core.navigation.AppActions
import com.safqah.app.core.navigation.LocalAppActions
import com.safqah.app.core.i18n.tr
import com.safqah.app.core.navigation.Route
import com.safqah.app.core.qr.QrLinks
import com.safqah.app.core.qr.scanQr
import com.safqah.app.feature.account.SCAN_QR_ROUTE
import com.safqah.app.core.navigation.SafqahNavHost
import com.safqah.app.data.auth.DeviceAccountPicker
import com.safqah.app.data.auth.GoogleAuthService
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.ThemeMode
import com.safqah.app.feature.account.AppDrawerContent
import com.safqah.app.feature.account.AppShellViewModel
import kotlinx.coroutines.launch
import com.safqah.app.core.i18n.Text

@Composable
fun SafqahApp(isDark: Boolean, shell: AppShellViewModel = viewModel()) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val user by shell.user.collectAsStateWithLifecycle()
    val unread by shell.unread.collectAsStateWithLifecycle()
    val signingIn by shell.signingIn.collectAsStateWithLifecycle()
    val message by shell.message.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentCategory = backStackEntry?.arguments?.getString(Route.Category.ARG)
    val showBottomBar = currentRoute == Route.Home.path ||
        currentRoute == Route.MyBids.path ||
        currentRoute == Route.Wallet.path
    var showAbout by remember { mutableStateOf(false) }

    // طلب إذن الإشعارات (أندرويد 13+) أول مرة فقط
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        val prefs = AppModule.prefs
        if (Build.VERSION.SDK_INT >= 33 &&
            !AppModule.notificationHelper.hasPermission() &&
            !prefs.getBoolean("notif_permission_asked", false)
        ) {
            prefs.edit().putBoolean("notif_permission_asked", true).apply()
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(com.safqah.app.core.i18n.tr(it))
            shell.clearMessage()
        }
    }

    // اختيار حساب Google من الجهاز (يعمل بدون أي إعداد)
    val accountPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            shell.onDeviceAccountPicked(DeviceAccountPicker.emailFrom(result.data))
        }
    }
    val signIn: () -> Unit = {
        if (GoogleAuthService.isConfigured) shell.signIn(context)
        else accountPicker.launch(DeviceAccountPicker.intent())
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateTo(route: String) {
        if (route == Route.Home.path || route == Route.MyBids.path || route == Route.Wallet.path) {
            navigateTab(route)
        } else {
            navController.navigate(route) { launchSingleTop = true }
        }
    }

    val actions = remember(unread, user) {
        AppActions(
            openDrawer = { scope.launch { drawerState.open() } },
            openNotifications = { navigateTo(Route.Notifications.path) },
            openWallet = { navigateTab(Route.Wallet.path) },
            openSettings = { navigateTo(Route.Settings.path) },
            signIn = signIn,
            signOut = { shell.signOut() },
            user = user,
            hasUnread = unread > 0,
        )
    }

    CompositionLocalProvider(LocalAppActions provides actions) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = showBottomBar || drawerState.isOpen,
            drawerContent = {
                AppDrawerContent(
                    user = user,
                    unread = unread,
                    signingIn = signingIn,
                    currentRoute = currentRoute,
                    currentCategory = currentCategory,
                    isDark = isDark,
                    onToggleDark = { shell.setThemeMode(if (it) ThemeMode.DARK else ThemeMode.LIGHT) },
                    onNavigate = { route ->
                        scope.launch { drawerState.close() }
                        if (route == SCAN_QR_ROUTE) {
                            scanQr(
                                context,
                                onResult = { raw ->
                                    when (val t = QrLinks.parse(raw)) {
                                        is QrLinks.Target.LiveAuction -> navController.navigate(Route.LiveAuction.create(t.id))
                                        is QrLinks.Target.Asset -> navController.navigate(Route.AssetDetails.create(t.id))
                                        null -> scope.launch { snackbarHostState.showSnackbar(tr("هذا الكود ليس من تطبيق صفقة")) }
                                    }
                                },
                                onError = { msg ->
                                    if (msg.isNotBlank()) scope.launch { snackbarHostState.showSnackbar(tr("تعذر فتح الماسح على هذا الجهاز")) }
                                },
                            )
                        } else if (route != currentRoute) navigateTo(route)
                    },
                    onSignIn = signIn,
                    onSignOut = {
                        scope.launch { drawerState.close() }
                        shell.signOut()
                    },
                    onAbout = {
                        scope.launch { drawerState.close() }
                        showAbout = true
                    },
                )
            },
        ) {
            Scaffold(
                containerColor = SafqahBackground,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomBar) {
                        SafqahBottomBar(currentRoute = currentRoute, onNavigate = ::navigateTab)
                    }
                },
            ) { padding ->
                SafqahNavHost(navController = navController, modifier = Modifier.padding(padding))
            }
        }
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = SurfaceMid,
            title = { Text("صفقة", color = OnSurfaceText, style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    "منصة مزادات حية للسيارات والعقارات والمقتنيات.\nالإصدار 2.0",
                    color = OnSurfaceMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) { Text("تمام", color = AccentText) }
            },
        )
    }
}
