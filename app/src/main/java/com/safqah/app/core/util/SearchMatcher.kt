package com.safqah.app.core.util

import com.safqah.app.domain.model.Auction

/**
 * بحث عربي حقيقي: يتجاهل التشكيل والتطويل واختلاف الهمزات (أ إ آ = ا) و(ة = ه) و(ى = ي)
 * ويقبل الأرقام العربية والإنجليزية، ويطابق كل كلمة في البحث (AND) داخل
 * العنوان + القسم + الموقع + رقم المزاد، ويرتب بالأقرب صلة.
 */
object SearchMatcher {

    fun normalize(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in ArabicNumberFormat.toWesternDigits(input.lowercase())) {
            when (ch) {
                in '\u064B'..'\u065F', '\u0670', '\u0640' -> Unit          // تشكيل + تطويل
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                'ة' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    private fun tokens(query: String): List<String> =
        normalize(query).split(Regex("\\s+")).filter { it.isNotBlank() }

    /** 0 = لا يطابق. الأعلى = أقرب. */
    fun score(auction: Auction, query: String): Int {
        val words = tokens(query)
        if (words.isEmpty()) return 1
        val title = normalize(auction.title)
        val rest = normalize("${auction.categoryLabel} ${auction.category.label} ${auction.location.orEmpty()} ${auction.id}")
        var total = 0
        for (w in words) {
            total += when {
                title.startsWith(w) -> 5
                title.split(' ').any { it.startsWith(w) } -> 4
                title.contains(w) -> 3
                rest.contains(w) -> 1
                else -> return 0   // كلمة ما لقيناهاش => المزاد مش مطابق
            }
        }
        return total
    }
}
