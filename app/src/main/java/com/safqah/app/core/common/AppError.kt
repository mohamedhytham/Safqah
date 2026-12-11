package com.safqah.app.core.common

import com.safqah.app.core.util.CurrencyFormatter
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * أخطاء موحدة جاهزة للـ API. حوّل أي Exception إلى AppError بـ toAppError()
 * وكل الشاشات بتعرض نفس الرسائل (ErrorView) وبتعرف لو ينفع "إعادة المحاولة".
 */
sealed class AppError(val userMessage: String, val retryable: Boolean = true) {
    data object Network : AppError("تعذر الاتصال بالإنترنت. تأكد من الشبكة وحاول مرة أخرى.")
    data object Timeout : AppError("استغرق الطلب وقتاً أطول من المتوقع. حاول مرة أخرى.")
    data object NotFound : AppError("لم نعثر على المطلوب. ربما تم حذفه أو انتهى.", retryable = false)
    data object InsufficientBalance : AppError("رصيد المحفظة لا يكفي لحجز التأمين. أودع رصيداً ثم حاول.", retryable = false)
    data object AuctionClosed : AppError("هذا المزاد غير متاح للمزايدة الآن.", retryable = false)
    data class BidTooLow(val minimum: Long) :
        AppError("تم تجاوز عطاءك. الحد الأدنى الآن ${CurrencyFormatter.money(minimum)}.", retryable = false)
    data class Validation(val detail: String) : AppError(detail, retryable = false)
    data class Unknown(val detail: String? = null) : AppError(detail ?: "حدث خطأ غير متوقع. حاول مرة أخرى.")
}

class AppException(val error: AppError) : Exception(error.userMessage)

fun Throwable.toAppError(): AppError = when (this) {
    is AppException -> error
    is UnknownHostException -> AppError.Network
    is SocketTimeoutException -> AppError.Timeout
    is IOException -> AppError.Network
    else -> AppError.Unknown()
}
