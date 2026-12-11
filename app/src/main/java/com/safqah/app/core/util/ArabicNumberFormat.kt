package com.safqah.app.core.util

object ArabicNumberFormat {
    /** حوّل أي نص فيه أرقام إنجليزية إلى هندية: 585,000 -> ٥٨٥,٠٠٠ */
    fun toArabicDigits(input: String): String = buildString {
        input.forEach { ch ->
            append(if (ch in '0'..'9') ('\u0660' + (ch - '0')) else ch)
        }
    }

    /** ٥٨٥ أو ۵۸۵ -> 585 (للحقول اللي المستخدم بيكتب فيها بكيبورد عربي) */
    fun toWesternDigits(input: String): String = buildString {
        input.forEach { ch ->
            append(
                when (ch) {
                    in '\u0660'..'\u0669' -> '0' + (ch - '\u0660')
                    in '\u06F0'..'\u06F9' -> '0' + (ch - '\u06F0')
                    else -> ch
                }
            )
        }
    }

    /** يخرج أرقام غربية فقط من أي نص (يشيل الفواصل والمسافات). */
    fun digitsOnly(input: String): String = toWesternDigits(input).filter { it in '0'..'9' }
}
