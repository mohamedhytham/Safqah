package com.safqah.app.feature.account

import android.content.Context
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.safqah.app.data.auth.GoogleAuthService
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.model.ThemeMode
import com.safqah.app.domain.model.UserProfile
import com.safqah.app.domain.repository.AuthRepository
import com.safqah.app.domain.repository.NotificationRepository
import com.safqah.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** حالة الغلاف العام للتطبيق: المستخدم المسجل + عدد الإشعارات غير المقروءة. */
class AppShellViewModel(
    private val authRepository: AuthRepository = AppModule.authRepository,
    notificationRepository: NotificationRepository = AppModule.notificationRepository,
    private val notifier: AppNotifier = AppModule.notifier,
    private val settings: SettingsRepository = AppModule.settingsRepository,
) : ViewModel() {

    val user: StateFlow<UserProfile?> = authRepository.user

    val unread: StateFlow<Int> = notificationRepository.observe()
        .map { list -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val themeMode: StateFlow<ThemeMode> = settings.themeMode
    fun setThemeMode(mode: ThemeMode) = settings.setThemeMode(mode)

    private val _signingIn = MutableStateFlow(false)
    val signingIn: StateFlow<Boolean> = _signingIn.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun signIn(context: Context) {
        if (_signingIn.value) return
        viewModelScope.launch {
            _signingIn.value = true
            val result = GoogleAuthService.signIn(context)
            result
                .onSuccess { profile ->
                    authRepository.saveUser(profile)
                    notifier.notify("أهلاً ${profile.name}", "تم ربط حسابك ${profile.email} بنجاح.", NotificationType.ACCOUNT)
                    _message.value = "تم تسجيل الدخول بحساب ${profile.email}"
                }
                .onFailure { e ->
                    _message.value = when (e) {
                        is GoogleAuthService.MissingClientIdException ->
                            "ضيف Google Web Client ID في ملف AuthConfig.kt (الخطوات في README)"
                        is GetCredentialCancellationException -> "تم إلغاء تسجيل الدخول"
                        is NoCredentialException ->
                            "مفيش حساب Google على الجهاز. ضيف حساب من إعدادات الجهاز وجرّب تاني"
                        else -> "تعذر تسجيل الدخول: ${e.message ?: "خطأ غير معروف"}"
                    }
                }
            _signingIn.value = false
        }
    }

    /** يُستدعى بعد اختيار حساب Google من الجهاز (بدون إعداد Cloud). */
    fun onDeviceAccountPicked(email: String?) {
        if (email.isNullOrBlank()) {
            _message.value = "لم يتم اختيار حساب"
            return
        }
        val profile = UserProfile(name = email.substringBefore("@"), email = email, photoUrl = null)
        authRepository.saveUser(profile)
        notifier.notify("أهلاً ${profile.name}", "تم ربط حسابك $email بنجاح.", NotificationType.ACCOUNT)
        _message.value = "تم ربط الحساب $email"
    }

    fun signOut() {
        authRepository.signOut()
        _message.value = "تم تسجيل الخروج"
    }

    fun clearMessage() { _message.value = null }
}
