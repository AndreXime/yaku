package com.yaku.app.contas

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

fun percentIncrease(initial: Double, finalValue: Double): Double? {
    if (initial == 0.0) return null
    return (finalValue - initial) / initial * 100.0
}

fun percentDecrease(initial: Double, finalValue: Double): Double? {
    if (initial == 0.0) return null
    return (initial - finalValue) / initial * 100.0
}

fun applyPercentIncrease(value: Double, percent: Double): Double =
    value * (1.0 + percent / 100.0)

fun applyPercentDecrease(value: Double, percent: Double): Double =
    value * (1.0 - percent / 100.0)

fun initialBeforeIncrease(finalValue: Double, percent: Double): Double? {
    val factor = 1.0 + percent / 100.0
    if (factor == 0.0) return null
    return finalValue / factor
}

fun initialBeforeDecrease(finalValue: Double, percent: Double): Double? {
    val factor = 1.0 - percent / 100.0
    if (factor == 0.0) return null
    return finalValue / factor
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
