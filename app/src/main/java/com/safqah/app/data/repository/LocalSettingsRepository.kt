package com.safqah.app.data.repository

import android.content.SharedPreferences
import com.safqah.app.core.i18n.AppLanguage
import com.safqah.app.core.util.AppCurrency
import com.safqah.app.domain.model.NotificationSettings
import com.safqah.app.domain.model.ThemeMode
import com.safqah.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class LocalSettingsRepository(private val prefs: SharedPreferences) : SettingsRepository {

    private val theme = MutableStateFlow(
        runCatching { ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name)!!) }
            .getOrDefault(ThemeMode.SYSTEM)
    )
    private val notif = MutableStateFlow(
        NotificationSettings(
            bids = prefs.getBoolean("notify_bids", true),
            wallet = prefs.getBoolean("notify_wallet", true),
            auctions = prefs.getBoolean("notify_auctions", true),
        )
    )

    private val currencyFlow = MutableStateFlow(
        runCatching { AppCurrency.valueOf(prefs.getString("currency", AppCurrency.EGP.name)!!) }
            .getOrDefault(AppCurrency.EGP)
    )
    private val languageFlow = MutableStateFlow(
        runCatching { AppLanguage.valueOf(prefs.getString("language", AppLanguage.AR.name)!!) }
            .getOrDefault(AppLanguage.AR)
    )

    override val currency: StateFlow<AppCurrency> = currencyFlow
    override val language: StateFlow<AppLanguage> = languageFlow

    override fun setCurrency(value: AppCurrency) {
        prefs.edit().putString("currency", value.name).apply()
        currencyFlow.value = value
    }

    override fun setLanguage(value: AppLanguage) {
        prefs.edit().putString("language", value.name).apply()
        languageFlow.value = value
    }

    override val themeMode: StateFlow<ThemeMode> = theme
    override val notificationSettings: StateFlow<NotificationSettings> = notif

    override fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
        theme.value = mode
    }

    override fun setNotificationSettings(settings: NotificationSettings) {
        prefs.edit()
            .putBoolean("notify_bids", settings.bids)
            .putBoolean("notify_wallet", settings.wallet)
            .putBoolean("notify_auctions", settings.auctions)
            .apply()
        notif.value = settings
    }
}
