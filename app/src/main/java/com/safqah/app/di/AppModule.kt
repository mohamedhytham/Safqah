package com.safqah.app.di

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import com.safqah.app.core.notification.NotificationHelper
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.data.engine.AuctionEventsEngine
import com.safqah.app.data.repository.FakeAuctionRepository
import com.safqah.app.data.repository.FakeBidRepository
import com.safqah.app.data.repository.FakeWalletRepository
import com.safqah.app.data.repository.InMemoryNotificationRepository
import com.safqah.app.data.repository.LocalAuthRepository
import com.safqah.app.data.repository.LocalCardRepository
import com.safqah.app.data.repository.LocalRatingRepository
import com.safqah.app.data.repository.LocalSettingsRepository
import com.safqah.app.domain.repository.AuctionRepository
import com.safqah.app.domain.repository.AuthRepository
import com.safqah.app.domain.repository.BidRepository
import com.safqah.app.domain.repository.CardRepository
import com.safqah.app.domain.repository.NotificationRepository
import com.safqah.app.domain.repository.RatingRepository
import com.safqah.app.domain.repository.SettingsRepository
import com.safqah.app.domain.repository.WalletRepository

/** حقن يدوي بسيط. يتهيأ من SafqahApplication.onCreate(). */
object AppModule {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val context: Context get() = appContext

    val prefs: SharedPreferences by lazy {
        appContext.getSharedPreferences("safqah_prefs", Context.MODE_PRIVATE)
    }

    /** نطاق عمل التطبيق كله (محرك الأحداث). */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val fakeAuctions by lazy { FakeAuctionRepository() }
    val auctionRepository: AuctionRepository get() = fakeAuctions
    val walletRepository: WalletRepository by lazy { FakeWalletRepository() }
    private val fakeBids by lazy { FakeBidRepository(fakeAuctions, walletRepository) }
    val bidRepository: BidRepository get() = fakeBids
    val ratingRepository: RatingRepository by lazy { LocalRatingRepository(prefs) }

    private var engine: AuctionEventsEngine? = null

    /** يشغّل محاكاة السوق (انتهاء المزادات، منافسين، تنبيهات). يُستبدل بـ Push/WebSocket عند ربط API. */
    /** يطبّق العملة واللغة المحفوظتين قبل أول شاشة. */
    fun applySavedPreferences() {
        com.safqah.app.core.util.CurrencyFormatter.current = settingsRepository.currency.value
        com.safqah.app.core.i18n.I18n.language = settingsRepository.language.value
    }

    fun startBackgroundEngine() {
        if (engine == null) {
            engine = AuctionEventsEngine(fakeAuctions, fakeBids, notifier, appScope).also { it.start() }
        }
    }

    val notificationRepository: NotificationRepository by lazy { InMemoryNotificationRepository() }
    val cardRepository: CardRepository by lazy { LocalCardRepository(prefs) }
    val authRepository: AuthRepository by lazy { LocalAuthRepository(prefs) }
    val settingsRepository: SettingsRepository by lazy { LocalSettingsRepository(prefs) }

    val notificationHelper: NotificationHelper by lazy { NotificationHelper(appContext) }
    val notifier: AppNotifier by lazy { AppNotifier(notificationRepository, notificationHelper, settingsRepository) }
}
