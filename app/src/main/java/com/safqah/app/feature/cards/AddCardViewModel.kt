package com.safqah.app.feature.cards

import androidx.lifecycle.ViewModel
import com.safqah.app.core.util.CardValidator
import com.safqah.app.data.notification.AppNotifier
import com.safqah.app.di.AppModule
import com.safqah.app.domain.model.CardBrand
import com.safqah.app.domain.model.NotificationType
import com.safqah.app.domain.repository.CardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AddCardUiState(
    val number: String = "",   // أرقام فقط
    val holder: String = "",
    val expiry: String = "",   // أرقام فقط MMYY
    val cvv: String = "",
    val showErrors: Boolean = false,
    val saved: Boolean = false,
) {
    val brand: CardBrand get() = CardValidator.detectBrand(number)
    val numberFormatted: String get() = CardValidator.formatNumber(number, brand)
    val expiryFormatted: String get() = CardValidator.formatExpiry(expiry)

    val numberValid: Boolean
        get() = number.length == CardValidator.maxLength(brand) && CardValidator.luhn(number)
    val holderValid: Boolean get() = holder.trim().length >= 3
    val expiryValid: Boolean get() = CardValidator.isExpiryValid(expiry)
    val cvvValid: Boolean get() = cvv.length == (if (brand == CardBrand.AMEX) 4 else 3)
    val formValid: Boolean get() = numberValid && holderValid && expiryValid && cvvValid
}

class AddCardViewModel(
    private val repository: CardRepository = AppModule.cardRepository,
    private val notifier: AppNotifier = AppModule.notifier,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddCardUiState())
    val uiState: StateFlow<AddCardUiState> = _uiState.asStateFlow()

    fun onNumber(raw: String) = _uiState.update {
        val digits = CardValidator.digitsOnly(raw)
        val max = CardValidator.maxLength(CardValidator.detectBrand(digits))
        it.copy(number = digits.take(max))
    }

    fun onHolder(raw: String) = _uiState.update { it.copy(holder = raw.take(40)) }

    fun onExpiry(raw: String) = _uiState.update { it.copy(expiry = CardValidator.digitsOnly(raw).take(4)) }

    fun onCvv(raw: String) = _uiState.update { it.copy(cvv = CardValidator.digitsOnly(raw).take(4)) }

    fun save() {
        val s = _uiState.value
        if (!s.formValid) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        // نخزن آخر 4 أرقام فقط. رقم البطاقة الكامل و CVV لا يُحفظان.
        repository.addCard(s.brand, s.number.takeLast(4), s.holder.trim(), s.expiryFormatted)
        notifier.notify(
            "تمت إضافة بطاقة",
            "${s.brand.label} المنتهية بـ ${s.number.takeLast(4)} جاهزة لإيداع الرصيد.",
            NotificationType.WALLET,
        )
        _uiState.update { it.copy(saved = true, number = "", cvv = "") }
    }
}
