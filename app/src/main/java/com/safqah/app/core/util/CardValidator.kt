package com.safqah.app.core.util

import com.safqah.app.domain.model.CardBrand
import java.util.Calendar

object CardValidator {

    fun digitsOnly(input: String): String = input.filter { it.isDigit() }

    fun luhn(digits: String): Boolean {
        if (digits.isEmpty()) return false
        var sum = 0
        var alternate = false
        for (i in digits.indices.reversed()) {
            var n = digits[i] - '0'
            if (alternate) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            alternate = !alternate
        }
        return sum % 10 == 0
    }

    fun detectBrand(digits: String): CardBrand {
        val two = digits.take(2).toIntOrNull() ?: -1
        val four = if (digits.length >= 4) digits.take(4).toIntOrNull() ?: -1 else -1
        return when {
            digits.startsWith("4") -> CardBrand.VISA
            two in 51..55 || four in 2221..2720 -> CardBrand.MASTERCARD
            two == 34 || two == 37 -> CardBrand.AMEX
            else -> CardBrand.OTHER
        }
    }

    fun maxLength(brand: CardBrand): Int = if (brand == CardBrand.AMEX) 15 else 16

    fun formatNumber(digits: String, brand: CardBrand): String {
        return if (brand == CardBrand.AMEX) {
            // 4-6-5
            listOf(digits.take(4), digits.drop(4).take(6), digits.drop(10).take(5))
                .filter { it.isNotEmpty() }.joinToString(" ")
        } else {
            digits.chunked(4).joinToString(" ")
        }
    }

    fun formatExpiry(digits: String): String =
        if (digits.length <= 2) digits else "${digits.take(2)}/${digits.drop(2)}"

    fun isExpiryValid(digits: String): Boolean {
        if (digits.length != 4) return false
        val month = digits.take(2).toInt()
        val year = 2000 + digits.drop(2).toInt()
        if (month !in 1..12) return false
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH) + 1
        return year > currentYear || (year == currentYear && month >= currentMonth)
    }
}
