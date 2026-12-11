package com.safqah.app.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * ألوان التطبيق: أبيض + أسود + لبني (Light Blue).
 * الفاتح: خلفية بيضاء ونص أسود. الداكن: خلفية سوداء ونص أبيض.
 *
 * ⚠️ ممنوع استخدام Color(0x...) أو Color.White / Color.Black داخل الشاشات.
 *    استخدم الاختصارات اللي تحت (Accent, OnMedia, MediaScrim ...) وعدّل اللون من هنا فقط.
 */
@Immutable
class SafqahPalette(
    val isDark: Boolean,
    val background: Color,
    val surfaceLowest: Color,
    val surfaceLow: Color,
    val surfaceMid: Color,
    val surfaceHigh: Color,
    val surfaceHighest: Color,
    val text: Color,
    val textMuted: Color,
    val outline: Color,
    val outlineSoft: Color,
    val accent: Color,            // اللبني: خلفيات الأزرار
    val accentText: Color,        // اللبني: نصوص وأيقونات فوق الخلفية
    val onAccent: Color,          // نص فوق اللبني
    val accentContainer: Color,   // خلفية هادئة لعناصر مختارة (شرائح، مؤشرات)
    val onAccentContainer: Color,
    val success: Color,
    val live: Color,
    val danger: Color,
    val onDanger: Color,
    val errorContainer: Color,
    val warning: Color,           // تنبيهات "ينتهي قريباً"
    val ratingStar: Color,        // نجوم التقييم
    // ---- ألوان فوق الصور (ثابتة في الفاتح والداكن لأن الصورة خلفها متغيرة) ----
    val onMedia: Color,           // نص/أيقونات فوق الصور
    val mediaScrim: Color,        // خلفية كبسولات فوق الصور
    val mediaGradientTop: Color,
    val mediaGradientBottom: Color,
    val urgent: Color,            // عدّاد الثواني الأخيرة فوق الصور
    // ---- بطاقة الدفع ----
    val cardGradientStart: Color,
    val cardGradientEnd: Color,
    // ---- QR: لازم أسود على أبيض دائماً عشان الكاميرات تقرأه حتى في الوضع الداكن ----
    val qrForeground: Color,
    val qrBackground: Color,
)

val DarkPalette = SafqahPalette(
    isDark = true,
    background = Color(0xFF050507),
    surfaceLowest = Color(0xFF000000),
    surfaceLow = Color(0xFF0F1013),
    surfaceMid = Color(0xFF16171B),
    surfaceHigh = Color(0xFF1F2025),
    surfaceHighest = Color(0xFF2A2C32),
    text = Color(0xFFFFFFFF),
    textMuted = Color(0xFFA6ADBB),
    outline = Color(0xFF6B7280),
    outlineSoft = Color(0xFF2B2E35),
    accent = Color(0xFF29B6F6),
    accentText = Color(0xFF4FC3F7),
    onAccent = Color(0xFF00131F),
    accentContainer = Color(0xFF0B3A52),
    onAccentContainer = Color(0xFFBFE9FF),
    success = Color(0xFF34D399),
    live = Color(0xFFEF4444),
    danger = Color(0xFFF87171),
    onDanger = Color(0xFF1A0505),
    errorContainer = Color(0xFF4A1D1D),
    warning = Color(0xFFFBBF24),
    ratingStar = Color(0xFFFBBF24),
    onMedia = Color(0xFFFFFFFF),
    mediaScrim = Color(0x99000000),
    mediaGradientTop = Color(0x59000000),
    mediaGradientBottom = Color(0x99000000),
    urgent = Color(0xFFFF6B6B),
    cardGradientStart = Color(0xFF0B1F2E),
    cardGradientEnd = Color(0xFF29B6F6),
    qrForeground = Color(0xFF000000),
    qrBackground = Color(0xFFFFFFFF),
)

val LightPalette = SafqahPalette(
    isDark = false,
    background = Color(0xFFFFFFFF),
    surfaceLowest = Color(0xFFFFFFFF),
    surfaceLow = Color(0xFFF6F9FC),
    surfaceMid = Color(0xFFEFF4F9),
    surfaceHigh = Color(0xFFE7EEF5),
    surfaceHighest = Color(0xFFDCE5EE),
    text = Color(0xFF0B0B0D),
    textMuted = Color(0xFF5A6472),
    outline = Color(0xFF8C96A3),
    outlineSoft = Color(0xFFD3DCE6),
    accent = Color(0xFF29B6F6),
    accentText = Color(0xFF0277BD),
    onAccent = Color(0xFF00131F),
    accentContainer = Color(0xFFD6F0FD),
    onAccentContainer = Color(0xFF00344F),
    success = Color(0xFF059669),
    live = Color(0xFFDC2626),
    danger = Color(0xFFDC2626),
    onDanger = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDE2E2),
    warning = Color(0xFFB45309),
    ratingStar = Color(0xFFF59E0B),
    onMedia = Color(0xFFFFFFFF),
    mediaScrim = Color(0x99000000),
    mediaGradientTop = Color(0x59000000),
    mediaGradientBottom = Color(0x99000000),
    urgent = Color(0xFFFF6B6B),
    cardGradientStart = Color(0xFF0B1F2E),
    cardGradientEnd = Color(0xFF29B6F6),
    qrForeground = Color(0xFF000000),
    qrBackground = Color(0xFFFFFFFF),
)

val LocalSafqahPalette = staticCompositionLocalOf { LightPalette }

// اختصارات تُستخدم داخل أي Composable مباشرة
val SafqahBackground: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.background
val SurfaceLowest: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.surfaceLowest
val SurfaceLow: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.surfaceLow
val SurfaceMid: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.surfaceMid
val SurfaceHigh: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.surfaceHigh
val SurfaceHighest: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.surfaceHighest
val OnSurfaceText: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.text
val OnSurfaceMuted: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.textMuted
val OutlineColor: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.outline
val OutlineSoft: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.outlineSoft
val Accent: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.accent
val AccentText: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.accentText
val OnAccent: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.onAccent
val AccentContainer: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.accentContainer
val OnAccentContainer: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.onAccentContainer
val Success: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.success
val LiveRed: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.live
val Danger: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.danger
val OnDanger: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.onDanger
val ErrorContainer: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.errorContainer
val Warning: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.warning
val RatingStar: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.ratingStar
val OnMedia: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.onMedia
val MediaScrim: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.mediaScrim
val MediaGradientTop: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.mediaGradientTop
val MediaGradientBottom: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.mediaGradientBottom
val UrgentOnMedia: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.urgent
val CardGradientStart: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.cardGradientStart
val CardGradientEnd: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.cardGradientEnd
val QrForeground: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.qrForeground
val QrBackground: Color @Composable @ReadOnlyComposable get() = LocalSafqahPalette.current.qrBackground
