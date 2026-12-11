package com.safqah.app.core.navigation

import androidx.compose.runtime.compositionLocalOf
import com.safqah.app.domain.model.UserProfile

/** أفعال وحالة عامة تستخدمها كل الشاشات (القائمة، الإشعارات، المحفظة، الإعدادات، الحساب). */
class AppActions(
    val openDrawer: () -> Unit,
    val openNotifications: () -> Unit,
    val openWallet: () -> Unit,
    val openSettings: () -> Unit,
    val signIn: () -> Unit,
    val signOut: () -> Unit,
    val user: UserProfile?,
    val hasUnread: Boolean,
)

val LocalAppActions = compositionLocalOf {
    AppActions({}, {}, {}, {}, {}, {}, null, false)
}
