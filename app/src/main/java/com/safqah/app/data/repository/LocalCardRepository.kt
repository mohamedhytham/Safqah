package com.safqah.app.data.repository

import android.content.SharedPreferences
import com.safqah.app.domain.model.CardBrand
import com.safqah.app.domain.model.PaymentCard
import com.safqah.app.domain.repository.CardRepository
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * يحفظ البطاقات على الجهاز (آخر 4 أرقام + الاسم + الانتهاء فقط).
 * الدفع الحقيقي يحتاج بوابة دفع (Moyasar / HyperPay / Stripe ...) وتحويل البطاقة لـ Token.
 */
class LocalCardRepository(private val prefs: SharedPreferences) : CardRepository {

    private val cards = MutableStateFlow(load())

    override fun observeCards(): Flow<List<PaymentCard>> = cards

    override fun addCard(brand: CardBrand, last4: String, holder: String, expiry: String) {
        val card = PaymentCard(
            id = UUID.randomUUID().toString(),
            brand = brand,
            last4 = last4,
            holder = holder.replace("|", " ").replace("\n", " ").trim(),
            expiry = expiry,
            isDefault = cards.value.isEmpty(),
        )
        cards.update { it + card }
        save()
    }

    override fun remove(id: String) {
        cards.update { list ->
            val rest = list.filterNot { it.id == id }
            if (rest.isNotEmpty() && rest.none { it.isDefault }) {
                listOf(rest.first().copy(isDefault = true)) + rest.drop(1)
            } else rest
        }
        save()
    }

    override fun setDefault(id: String) {
        cards.update { list -> list.map { it.copy(isDefault = it.id == id) } }
        save()
    }

    private fun save() {
        val text = cards.value.joinToString("\n") {
            listOf(it.id, it.brand.name, it.last4, it.holder, it.expiry, it.isDefault).joinToString("|")
        }
        prefs.edit().putString(KEY, text).apply()
    }

    private fun load(): List<PaymentCard> {
        val text = prefs.getString(KEY, "").orEmpty()
        if (text.isBlank()) return emptyList()
        return text.lines().mapNotNull { line ->
            val p = line.split("|")
            if (p.size < 6) return@mapNotNull null
            PaymentCard(
                id = p[0],
                brand = runCatching { CardBrand.valueOf(p[1]) }.getOrDefault(CardBrand.OTHER),
                last4 = p[2],
                holder = p[3],
                expiry = p[4],
                isDefault = p[5].toBoolean(),
            )
        }
    }

    private companion object {
        const val KEY = "cards_v1"
    }
}
