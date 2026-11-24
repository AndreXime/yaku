package com.everyday.app.contas

import kotlin.math.pow

fun percentOf(percent: Double, value: Double): Double = value * percent / 100.0

fun whatPercent(part: Double, whole: Double): Double? {
    if (whole == 0.0) return null
    return part / whole * 100.0
}

fun percentChange(initial: Double, finalValue: Double): Double? {
    if (initial == 0.0) return null
    return (finalValue - initial) / initial * 100.0
}

data class DiscountResult(
    val discountAmount: Double,
    val finalPrice: Double,
)

fun applyDiscount(originalPrice: Double, discountPercent: Double): DiscountResult? {
    if (originalPrice < 0.0 || discountPercent < 0.0) return null
    val discountAmount = originalPrice * discountPercent / 100.0
    return DiscountResult(
        discountAmount = discountAmount,
        finalPrice = originalPrice - discountAmount,
    )
}

data class InvestmentResult(
    val finalAmount: Double,
    val interestEarned: Double,
)

fun compoundInvestment(
    principal: Double,
    annualRatePercent: Double,
    years: Int,
    months: Int,
): InvestmentResult? {
    if (principal < 0.0 || annualRatePercent < 0.0 || years < 0 || months < 0) return null
    val periods = years * 12 + months
    if (periods == 0) {
        return InvestmentResult(finalAmount = principal, interestEarned = 0.0)
    }
    val annualRate = annualRatePercent / 100.0
    val monthlyRate = (1.0 + annualRate).pow(1.0 / 12.0) - 1.0
    val finalAmount = principal * (1.0 + monthlyRate).pow(periods.toDouble())
    return InvestmentResult(
        finalAmount = finalAmount,
        interestEarned = finalAmount - principal,
    )
}
