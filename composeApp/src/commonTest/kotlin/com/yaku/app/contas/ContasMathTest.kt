package com.yaku.app.contas

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ContasMathTest {
    private fun assertClose(expected: Double, actual: Double, eps: Double = 1e-6) {
        assertTrue(abs(expected - actual) <= eps, "expected $expected got $actual")
    }

    @Test
    fun percentOf_basic() {
        assertClose(30.0, percentOf(15.0, 200.0))
    }

    @Test
    fun whatPercent_basic_and_zeroWhole() {
        assertClose(25.0, whatPercent(50.0, 200.0)!!)
        assertNull(whatPercent(10.0, 0.0))
    }

    @Test
    fun percentChange_up_down_and_zeroInitial() {
        assertClose(50.0, percentChange(100.0, 150.0)!!)
        assertClose(-20.0, percentChange(100.0, 80.0)!!)
        assertNull(percentChange(0.0, 10.0))
    }

    @Test
    fun percentIncreaseAndDecrease() {
        assertClose(50.0, percentIncrease(100.0, 150.0)!!)
        assertClose(20.0, percentDecrease(100.0, 80.0)!!)
        assertNull(percentIncrease(0.0, 10.0))
        assertNull(percentDecrease(0.0, 10.0))
    }

    @Test
    fun applyAndReversePercentChange() {
        assertClose(110.0, applyPercentIncrease(100.0, 10.0))
        assertClose(90.0, applyPercentDecrease(100.0, 10.0))
        assertClose(100.0, initialBeforeIncrease(110.0, 10.0)!!)
        assertClose(100.0, initialBeforeDecrease(90.0, 10.0)!!)
        assertNull(initialBeforeDecrease(90.0, 100.0))
    }

    @Test
    fun compoundInvestment_oneYear_and_zeroPeriod() {
        val year = assertNotNull(compoundInvestment(1000.0, 12.0, 1, 0))
        assertClose(1120.0, year.finalAmount, eps = 1e-4)
        assertClose(year.finalAmount - 1000.0, year.interestEarned, eps = 1e-6)
        val zero = assertNotNull(compoundInvestment(1000.0, 12.0, 0, 0))
        assertClose(1000.0, zero.finalAmount)
        assertClose(0.0, zero.interestEarned)
        assertNull(compoundInvestment(-1.0, 10.0, 1, 0))
        assertNull(compoundInvestment(1000.0, -1.0, 1, 0))
        assertNull(compoundInvestment(1000.0, 10.0, -1, 0))
        assertNull(compoundInvestment(1000.0, 10.0, 0, -1))
    }
}
