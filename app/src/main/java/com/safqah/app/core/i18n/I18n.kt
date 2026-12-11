package com.safqah.app.core.i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** اللغات المدعومة. لإضافة لغة جديدة: أضف قيمة هنا + قاموس ترجمة في EnglishStrings (أو ملف مماثل). */
enum class AppLanguage(val code: String, val nativeName: String, val isRtl: Boolean) {
    AR("ar", "العربية", true),
    EN("en", "English", false),
}

/**
 * اللغة الحالية (State: أي Composable بيقرأها بيتحدث تلقائياً عند التغيير).
 * النص العربي هو "المفتاح": tr("نص عربي") بيرجع نفسه بالعربي، أو ترجمته في الإنجليزي.
 */
object I18n {
    var language by mutableStateOf(AppLanguage.AR)

    val isArabic: Boolean get() = language == AppLanguage.AR

    fun tr(ar: String): String = when (language) {
        AppLanguage.AR -> ar
        AppLanguage.EN -> EnglishStrings.map[ar] ?: EnglishStrings.translateTemplate(ar) ?: ar
    }

    /** اختصار للنصوص الديناميكية: pick("منذ دقيقة", "1 min ago"). */
    fun pick(ar: String, en: String): String = if (isArabic) ar else en
}

fun tr(ar: String): String = I18n.tr(ar)
