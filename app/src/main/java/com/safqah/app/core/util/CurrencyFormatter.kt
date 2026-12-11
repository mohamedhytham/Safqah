package com.safqah.app.core.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.safqah.app.core.i18n.I18n
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

/**
 * العملات المدعومة. كل المبالغ في التطبيق مخزنة بالجنيه المصري (العملة الأساسية)
 * وبتتحول عند العرض فقط. perBase = كام وحدة من العملة مقابل 1 جنيه.
 *
 * ⚠️ الأسعار تقريبية ثابتة للتجربة. عند ربط API ضع أسعار الصرف الحية هنا (rates من السيرفر).
 */
enum class AppCurrency(
    val code: String,
    private val arSymbol: String,
    private val enSymbol: String,
    private val arName: String,
    private val enName: String,
    val perBase: Double,
) {
    EGP("EGP", "ج.م", "EGP", "جنيه مصري", "Egyptian pound", 1.0),
    USD("USD", "$", "$", "دولار أمريكي", "US dollar", 0.02),      // 1$ ≈ 50 ج.م
    SAR("SAR", "ر.س", "SAR", "ريال سعودي", "Saudi riyal", 0.075); // 1 ر.س ≈ 13.3 ج.م

    val symbol: String get() = if (I18n.isArabic) arSymbol else enSymbol
    val label: String get() = if (I18n.isArabic) arName else enName
}

/**
 * مكان واحد للعملة والأسعار في التطبيق كله. كل الدوال بتاخد المبلغ بالعملة الأساسية (جنيه)
 * وبترجّعه مُحوّلاً ومنسّقاً بالعملة المختارة. الأسعار بتتكتب داخل "عزل اتجاهي"
 * عشان الرقم والعملة والعلامة (+) ما يتبدلوش أماكنهم جوه الجمل.
 */
object CurrencyFormatter {
    /** العملة المختارة (State: الشاشات بتتحدث لما تتغير). */
    var current by mutableStateOf(AppCurrency.EGP)

    val SYMBOL: String get() = current.symbol

    private const val RLI = "\u2067"
    private const val LRI = "\u2066"
    private const val PDI = "\u2069"
    private val iso: String get() = if (I18n.isArabic) RLI else LRI

    /** من الجنيه إلى العملة المختارة. */
    fun convert(base: Long): Long = (base * current.perBase).roundToLong()

    /** من العملة المختارة (اللي المستخدم كتبها) إلى الجنيه للتخزين. */
    fun toBase(display: Long): Long = (display / current.perBase).roundToLong()

    /** رقم عادي بفواصل (للأعداد غير المالية). */
    fun number(value: Long): String = NumberFormat.getInstance(Locale.US).format(value)

    /** المبلغ محوّلاً بدون رمز العملة: 585000 -> "585,000". */
    fun amount(base: Long): String = number(convert(base))

    /** 585000 -> "585,000 ج.م" */
    fun money(base: Long): String = "$iso${amount(base)} $SYMBOL$PDI"

    /** 2500 -> "+2,500 ج.م" */
    fun signed(base: Long): String = "$iso+${amount(base)} $SYMBOL$PDI"

    /** 100000 -> "100K ج.م" */
    fun compactMoney(base: Long): String = "$iso${compact(base)} $SYMBOL$PDI"

    fun sar(base: Long): String = money(base)

    /** 100000 -> 100K  /  3200000 -> 3.2M (بعد التحويل للعملة المختارة). */
    fun compact(base: Long): String {
        val value = convert(base)
        return when {
            value >= 1_000_000 ->
                if (value % 1_000_000 == 0L) "${value / 1_000_000}M" else String.format(Locale.US, "%.1fM", value / 1_000_000.0)
            value >= 1_000 -> "${value / 1_000}K"
            else -> value.toString()
        }
    }
}
