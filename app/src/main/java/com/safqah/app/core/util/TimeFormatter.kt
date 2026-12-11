package com.safqah.app.core.util

import com.safqah.app.core.i18n.I18n
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object TimeFormatter {
    const val DAY_MILLIS = 24 * 60 * 60 * 1000L

    // عربي بأرقام لاتينية وتقويم ميلادي (عشان يطابق باقي أرقام التطبيق)
    private val arabicLatnDigits: Locale = Locale.Builder()
        .setLanguage("ar").setRegion("SA")
        .setUnicodeLocaleKeyword("nu", "latn")
        .build()

    private val locale: Locale get() = if (I18n.isArabic) arabicLatnDigits else Locale.ENGLISH
    private val comma: String get() = if (I18n.isArabic) "،" else ","

    fun formatHms(millis: Long): String {
        val totalSeconds = (millis / 1000).coerceAtLeast(0)
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    /** عدد الأيام الكاملة في المدة (للعدادات اللي أكتر من 24 ساعة). */
    fun daysPart(millis: Long): Long = (millis / DAY_MILLIS).coerceAtLeast(0)

    /** الساعات:الدقائق:الثواني بعد خصم الأيام الكاملة. */
    fun hmsAfterDays(millis: Long): String = formatHms(millis.coerceAtLeast(0) % DAY_MILLIS)

    /** "الأربعاء، 15 ديسمبر • 04:00 م" بتوقيت جهاز المستخدم. */
    fun formatDateTime(millis: Long, zone: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("EEEE$comma d MMMM • hh:mm a", locale).apply {
            timeZone = zone
            calendar = Calendar.getInstance(zone, Locale.US) // ميلادي دائماً
        }.format(Date(millis))

    fun formatTime(millis: Long, zone: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("hh:mm a", locale).apply {
            timeZone = zone
            calendar = Calendar.getInstance(zone, Locale.US)
        }.format(Date(millis))

    fun formatDate(millis: Long, zone: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("EEEE$comma d MMMM yyyy", locale).apply {
            timeZone = zone
            calendar = Calendar.getInstance(zone, Locale.US)
        }.format(Date(millis))

    /** "اليوم • 04:00 م" / "غداً • 04:00 م" / تاريخ كامل. */
    fun formatSchedule(
        millis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        zone: TimeZone = TimeZone.getDefault(),
    ): String {
        fun dayStart(t: Long) = Calendar.getInstance(zone).apply {
            timeInMillis = t
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val diffDays = Math.round((dayStart(millis) - dayStart(nowMillis)) / DAY_MILLIS.toDouble())
        return when (diffDays) {
            0L -> "${I18n.pick("اليوم", "Today")} • ${formatTime(millis, zone)}"
            1L -> "${I18n.pick("غداً", "Tomorrow")} • ${formatTime(millis, zone)}"
            else -> formatDateTime(millis, zone)
        }
    }

    fun formatAgo(seconds: Int): String = when {
        seconds <= 0 -> I18n.pick("الآن", "Just now")
        seconds < 60 -> I18n.pick("منذ $seconds ثانية", "$seconds s ago")
        else -> I18n.pick("منذ ${seconds / 60} دقيقة", "${seconds / 60} min ago")
    }

    /** منذ دقيقة / ساعة / يوم من فرق زمني بالملي ثانية. */
    fun formatAgoMillis(diffMillis: Long): String {
        val minutes = diffMillis / 60_000
        return when {
            minutes < 1 -> I18n.pick("الآن", "Just now")
            minutes < 60 -> I18n.pick("منذ $minutes دقيقة", "$minutes min ago")
            minutes < 60 * 24 -> I18n.pick("منذ ${minutes / 60} ساعة", "${minutes / 60} h ago")
            else -> I18n.pick("منذ ${minutes / (60 * 24)} يوم", "${minutes / (60 * 24)} d ago")
        }
    }

    /** مدة قابلة للقراءة: 15 دقيقة / ساعة / 4 ساعات / يوم / 3 أيام. */
    fun formatDuration(millis: Long): String {
        val minutes = millis / 60_000
        val hours = millis / 3_600_000
        if (!I18n.isArabic) {
            return when {
                hours < 1 -> "$minutes min"
                hours < 24 -> "$hours h"
                hours % 24 == 0L -> "${hours / 24} d"
                else -> "$hours h"
            }
        }
        return when {
            hours < 1 -> "$minutes دقيقة"
            hours == 1L -> "ساعة"
            hours == 2L -> "ساعتان"
            hours < 11 -> "$hours ساعات"
            hours < 24 -> "$hours ساعة"
            hours == 24L -> "يوم"
            hours % 24 == 0L -> "${hours / 24} أيام"
            else -> "$hours ساعة"
        }
    }
}
