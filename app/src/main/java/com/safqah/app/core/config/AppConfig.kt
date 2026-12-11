package com.safqah.app.core.config

/**
 * إعدادات التشغيل التجريبي. عند ربط API حقيقي:
 *  - اجعل SIMULATE_MARKET_ACTIVITY = false (السيرفر هو اللي بيبعت مزايدات المنافسين).
 *  - ما عادش فيه FAKE_* لأن الـ Fake repositories هتتحذف.
 */
object AppConfig {
    /** زمن الاستجابة الوهمي لكل طلب. */
    const val FAKE_LATENCY_MS = 450L

    /** نسبة فشل الطلبات من 0.0 إلى 1.0. اجعلها 0.5 لتجربة شاشات الخطأ و"إعادة المحاولة". */
    const val FAKE_FAILURE_RATE = 0.0

    /** مزايدات منافسين وهمية + إنهاء المزادات تلقائياً (تعمل في الخلفية). */
    const val SIMULATE_MARKET_ACTIVITY = true
    const val MARKET_TICK_MS = 15_000L

    /** تنبيه "ينتهي قريباً" قبل النهاية بهذه المدة. */
    const val ENDING_SOON_ALERT_MS = 5 * 60_000L
}
