package com.bashabalance.app

import com.bashabalance.app.util.BillingMath
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth

class BillingMathTest {
    @Test fun meterBilling() = assertEquals(120000L, BillingMath.meterAmount("1250", "1400", "8"))
    @Test fun takaInputKeptAsPaisa() = assertEquals(12550L, BillingMath.toPaisa("125.50"))
    @Test fun exactTwoWaySplit() {
        assertEquals(mapOf(3L to 501L, 8L to 500L),
            BillingMath.split(1001L, listOf(8L to 1, 3L to 1)))
    }
    @Test(expected = IllegalArgumentException::class) fun backwardMeterReadingRejected() {
        BillingMath.meterAmount("400", "399", "8")
    }
    @Test(expected = IllegalArgumentException::class) fun zeroRateRejected() {
        BillingMath.meterAmount("100", "110", "0")
    }
    @Test fun threeWayExactSplit() {
        val shares = BillingMath.split(10001, listOf(3L to 1, 1L to 1, 2L to 1))
        assertEquals(10001L, shares.values.sum())
    }
    @Test fun proportionalSplit() {
        assertEquals(mapOf(1L to 60000L, 2L to 60000L, 3L to 30000L),
            BillingMath.split(150000, listOf(1L to 30, 2L to 30, 3L to 15)))
    }
    @Test fun midMonthMoveIn() = assertEquals(16, BillingMath.occupancyDays("2026-11-15", YearMonth.of(2026, 11)))
    @Test(expected = IllegalArgumentException::class) fun negativeChargeRejected() { BillingMath.toPaisa("-3") }
}
