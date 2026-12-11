package com.safqah.app.core.util

import com.safqah.app.domain.model.Auction
import com.safqah.app.domain.model.AuctionCategory
import com.safqah.app.domain.model.AuctionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** اختبارات تطبيع النص العربي في البحث. */
class SearchMatcherTest {

    @Test
    fun `removes diacritics and tatweel`() {
        assertEquals("بورش", SearchMatcher.normalize("بِوْرْش"))
        assertEquals("بورش", SearchMatcher.normalize("بـــورش"))
    }

    @Test
    fun `unifies hamza forms`() {
        assertEquals("احمد", SearchMatcher.normalize("أحمد"))
        assertEquals("اسلام", SearchMatcher.normalize("إسلام"))
        assertEquals("ادم", SearchMatcher.normalize("آدم"))
    }

    @Test
    fun `unifies ta marbuta and alef maqsura`() {
        assertEquals("مدرسه", SearchMatcher.normalize("مدرسة"))
        assertEquals("مصطفي", SearchMatcher.normalize("مصطفى"))
    }

    @Test
    fun `converts arabic indic digits`() {
        assertEquals("585", SearchMatcher.normalize("٥٨٥"))
    }

    @Test
    fun `lowercases latin text and trims`() {
        assertEquals("porsche 911", SearchMatcher.normalize("  Porsche 911 "))
    }

    @Test
    fun `scores a matching word and rejects a missing one`() {
        val auction = auction(title = "بورش 911 GT3 RS", location = "الرياض")
        assertTrue(SearchMatcher.score(auction, "بورش") > 0)
        assertEquals(0, SearchMatcher.score(auction, "رولكس"))
    }

    @Test
    fun `every word must match`() {
        val auction = auction(title = "فيلا مودرن ذكية", location = "الرياض")
        assertTrue(SearchMatcher.score(auction, "فيلا الرياض") > 0)
        assertEquals(0, SearchMatcher.score(auction, "فيلا جدة"))
    }

    @Test
    fun `empty query matches everything weakly`() {
        assertEquals(1, SearchMatcher.score(auction(title = "بورش"), "   "))
    }

    private fun auction(title: String, location: String? = null) = Auction(
        id = "9921",
        title = title,
        categoryLabel = "مركبات استثنائية",
        category = AuctionCategory.CARS,
        imageUrl = "ph_car",
        status = AuctionStatus.LIVE,
        currentBid = 585_000,
        startingPrice = 400_000,
        minIncrement = 2_500,
        bidsCount = 0,
        viewers = 0,
        endsAtMillis = 0L,
        totalDurationMillis = 0L,
        location = location,
    )
}
