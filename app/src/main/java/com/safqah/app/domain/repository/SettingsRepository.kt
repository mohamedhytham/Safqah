package com.safqah.app.domain.repository

import com.safqah.app.core.i18n.AppLanguage
import com.safqah.app.core.util.AppCurrency
import com.safqah.app.domain.model.NotificationSettings
import com.safqah.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>
    val notificationSettings: StateFlow<NotificationSettings>
    val currency: StateFlow<AppCurrency>
    val language: StateFlow<AppLanguage>
    fun setCurrency(value: AppCurrency)
    fun setLanguage(value: AppLanguage)
    fun setThemeMode(mode: ThemeMode)
    fun setNotificationSettings(settings: NotificationSettings)
}
