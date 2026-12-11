package com.safqah.app.feature.settings

import androidx.lifecycle.ViewModel
import com.safqah.app.core.i18n.AppLanguage
import com.safqah.app.core.i18n.I18n
import com.safqah.app.core.util.AppCurrency
import com.safqah.app.core.util.CurrencyFormatter
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.NotificationSettings
import com.safqah.app.domain.model.ThemeMode
import com.safqah.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val settings: SettingsRepository = AppModule.settingsRepository,
) : ViewModel() {

    val themeMode: StateFlow<ThemeMode> = settings.themeMode
    val notificationSettings: StateFlow<NotificationSettings> = settings.notificationSettings

    val currency: StateFlow<AppCurrency> = settings.currency
    val language: StateFlow<AppLanguage> = settings.language

    fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)

    /** تتطبق فوراً على كل الشاشات (State) وتتحفظ. */
    fun setCurrency(value: AppCurrency) {
        settings.setCurrency(value)
        CurrencyFormatter.current = value
    }

    fun setLanguage(value: AppLanguage) {
        settings.setLanguage(value)
        I18n.language = value
    }

    fun setBids(value: Boolean) =
        settings.setNotificationSettings(settings.notificationSettings.value.copy(bids = value))

    fun setWallet(value: Boolean) =
        settings.setNotificationSettings(settings.notificationSettings.value.copy(wallet = value))

    fun setAuctions(value: Boolean) =
        settings.setNotificationSettings(settings.notificationSettings.value.copy(auctions = value))
}
