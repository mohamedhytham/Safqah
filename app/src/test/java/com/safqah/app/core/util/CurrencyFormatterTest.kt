package com.safqah.app.core.util

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

/** اختبارات تحويل العملة: المبالغ مخزنة بالجنيه وبتتحول للعرض بس. */
class CurrencyFormatterTest {

    @After
    fun resetCurrency() {
        CurrencyFormatter.current = AppCurrency.EGP
    }

    @Test
    fun `base currency keeps the amount as is`() {
        CurrencyFormatter.current = AppCurrency.EGP
        assertEquals(585_000L, CurrencyFormatter.convert(585_000))
        assertEquals(585_000L, CurrencyFormatter.toBase(585_000))
    }

    @Test
    fun `converts base amount to the selected currency`() {
        CurrencyFormatter.current = AppCurrency.USD
        assertEquals(10_000L, CurrencyFormatter.convert(500_000))
        CurrencyFormatter.current = AppCurrency.SAR
        assertEquals(30_000L, CurrencyFormatter.convert(400_000))
    }

    @Test
    fun `converts back to base for storing`() {
        CurrencyFormatter.current = AppCurrency.USD
        assertEquals(500_000L, CurrencyFormatter.toBase(10_000))
    }

    @Test
    fun `rounds to the nearest unit`() {
        CurrencyFormatter.current = AppCurrency.USD
        // 1,234 × 0.02 = 24.68
        assertEquals(25L, CurrencyFormatter.convert(1_234))
    }

    @Test
    fun `compact amount uses the converted value`() {
        CurrencyFormatter.current = AppCurrency.USD
        assertEquals("10K", CurrencyFormatter.compact(500_000))
        CurrencyFormatter.current = AppCurrency.EGP
        assertEquals("585K", CurrencyFormatter.compact(585_000))
        assertEquals("3.2M", CurrencyFormatter.compact(3_200_000))
    }

    @Test
    fun `amount is formatted with thousands separators`() {
        CurrencyFormatter.current = AppCurrency.EGP
        assertEquals("585,000", CurrencyFormatter.amount(585_000))
    }
}
