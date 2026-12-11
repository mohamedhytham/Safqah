package com.safqah.app.data.auth

import android.accounts.AccountManager
import android.content.Intent
import android.os.Build

/**
 * يعرض شاشة اختيار حساب Google الموجود على الجهاز (Gmail) ويرجّع الإيميل.
 * لا يحتاج أي إعداد في Google Cloud. لكنه لا يعطي Token ولا صورة الحساب.
 * لو عايز تسجيل دخول كامل ضع GOOGLE_WEB_CLIENT_ID في AuthConfig.kt.
 */
object DeviceAccountPicker {

    @Suppress("DEPRECATION")
    fun intent(): Intent {
        val types = arrayOf("com.google")
        return if (Build.VERSION.SDK_INT >= 26) {
            AccountManager.newChooseAccountIntent(null, null, types, null, null, null, null)
        } else {
            AccountManager.newChooseAccountIntent(null, null, types, false, null, null, null, null)
        }
    }

    fun emailFrom(data: Intent?): String? = data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
}
