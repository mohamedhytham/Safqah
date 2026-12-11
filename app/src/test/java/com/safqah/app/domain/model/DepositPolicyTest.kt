package com.safqah.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** اختبارات مبلغ التأمين المحجوز عند أول عطاء. */
class DepositPolicyTest {

    @Test
    fun `high value auctions reserve fifty thousand`() {
        assertEquals(50_000L, DepositPolicy.forStartingPrice(400_000))
        assertEquals(50_000L, DepositPolicy.forStartingPrice(2_000_000))
    }

    @Test
    fun `mid range auctions reserve twenty thousand`() {
        assertEquals(20_000L, DepositPolicy.forStartingPrice(100_000))
        assertEquals(20_000L, DepositPolicy.forStartingPrice(399_999))
    }

    @Test
    fun `cheap auctions reserve five thousand`() {
        assertEquals(5_000L, DepositPolicy.forStartingPrice(99_999))
        assertEquals(5_000L, DepositPolicy.forStartingPrice(0))
    }
}
